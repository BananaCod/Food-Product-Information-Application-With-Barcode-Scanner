import json
import random
import statistics
import time
import urllib.error
import urllib.request
from collections import Counter
from concurrent.futures import ThreadPoolExecutor

BASE = "http://localhost:8080/api/products"
LIMIT_S = 1.0


def request(method, url, body=None):
    data = json.dumps(body).encode() if body is not None else None
    req = urllib.request.Request(url, data=data, method=method,
                                 headers={"Content-Type": "application/json"})
    start = time.perf_counter()
    try:
        with urllib.request.urlopen(req, timeout=30) as resp:
            code, payload = resp.status, resp.read()
    except urllib.error.HTTPError as e:
        code, payload = e.code, b""
    except Exception:
        code, payload = 0, b""
    return code, time.perf_counter() - start, payload


def new_product(barcode):
    return {"barcode": barcode, "name": "TEST wielu uzytkownikow", "brand": "Test",
            "kcal": 100, "protein": 1, "fat": 1, "carbohydrates": 1,
            "sugars": 1, "salt": 0.1}


def random_barcode():
    return "999" + "".join(random.choice("0123456789") for _ in range(10))


def run_parallel(func, args, workers):
    with ThreadPoolExecutor(workers) as pool:
        return list(pool.map(func, args))


def report(name, results, expected, check_time=True):
    codes = Counter(r[0] for r in results)
    times = [r[1] for r in results]
    ok = dict(codes) == expected
    if check_time:
        ok = ok and max(times) < LIMIT_S
    print(f"\n=== {name} ===")
    print(f"Kody HTTP: {dict(codes)} (oczekiwano: {expected})")
    print(f"Czas odpowiedzi: sredni {statistics.mean(times)*1000:.0f} ms, "
          f"maksymalny {max(times)*1000:.0f} ms")
    print("WYNIK:", "OK" if ok else "BLAD")
    return ok


def main():
    print("Pobieranie listy produktow...")
    code, _, payload = request("GET", BASE)
    if code != 200:
        print("Serwer nie odpowiada. Uruchom go przed testem.")
        return
    products = json.loads(payload)
    with_image = [p["barcode"] for p in products if p.get("imageUrl")]
    print(f"Produktow w bazie: {len(products)}, ze zdjeciem: {len(with_image)}")

    results = []

    # Test 1: ten sam kod, 20 klientow naraz -> 1x201, 19x409
    barcode = random_barcode()
    r = run_parallel(lambda _: request("POST", BASE, new_product(barcode)), range(20), 20)
    results.append(report("Test 1: 20 rownoleglych POST z tym samym kodem", r,
                          {201: 1, 409: 19}, check_time=False))

    # Test 2: 50 klientow pobiera rozne istniejace produkty
    sample = [random.choice(with_image) for _ in range(50)]
    r = run_parallel(lambda b: request("GET", f"{BASE}/{b}"), sample, 50)
    results.append(report("Test 2: 50 rownoleglych GET istniejacych produktow", r, {200: 50}))

    # Test 3: 20 klientow dodaje rozne produkty
    codes_list = [random_barcode() for _ in range(20)]
    r = run_parallel(lambda b: request("POST", BASE, new_product(b)), codes_list, 20)
    results.append(report("Test 3: 20 rownoleglych POST z roznymi kodami", r, {201: 20}))

    # Test 4: brakujacy produkt -> 404 dla wszystkich
    missing = "888" + "0" * 10
    r = run_parallel(lambda _: request("GET", f"{BASE}/{missing}"), range(30), 30)
    results.append(report("Test 4: 30 rownoleglych GET nieistniejacego produktu", r, {404: 30}))

    print("\n==============================")
    print(f"Zaliczone testy: {sum(results)} / {len(results)}")


if __name__ == "__main__":
    main()