"""Downloads freely licensed photos (Wikimedia Commons) for the Learn tab, with credits.

Each entry in tools/photos.json is either {"page": "<English Wikipedia page>"} (its lead photo)
or {"file": "<Commons file name>"}. Files not hosted on Commons (non-free) are skipped.
"""
import io, json, os, re, sys, time, urllib.parse, urllib.request
from PIL import Image

UA = {"User-Agent": "LittleSparksApp/1.0 (https://github.com/deekshit-dee/Preschool-Worksheets; educational kids app)"}
OUT = "app/src/main/assets/photos"
os.makedirs(OUT, exist_ok=True)
only = set(sys.argv[1:])

def get(url):
    req = urllib.request.Request(url, headers=UA)
    with urllib.request.urlopen(req, timeout=40) as r:
        return r.read()

spec = json.load(open("tools/photos.json", encoding="utf-8"))
credits_path = f"{OUT}/credits.json"
credits = json.load(open(credits_path, encoding="utf-8")) if os.path.exists(credits_path) else {}
ok, bad = [], []
for key, s in spec.items():
    if only and key not in only:
        continue
    try:
        fname = s.get("file")
        if not fname:
            d = json.loads(get("https://en.wikipedia.org/api/rest_v1/page/summary/" + urllib.parse.quote(s["page"].replace(" ", "_"))))
            src = (d.get("originalimage") or d.get("thumbnail") or {}).get("source")
            if not src:
                raise Exception("page has no lead image")
            fname = urllib.parse.unquote(src.split("?")[0].split("/")[-1])
            fname = re.sub(r"^\d+px-", "", fname)
            if fname.lower().endswith(".svg.png"):
                fname = fname[:-4]
        q = "https://commons.wikimedia.org/w/api.php?" + urllib.parse.urlencode({
            "action": "query", "titles": "File:" + fname, "prop": "imageinfo",
            "iiprop": "url|extmetadata", "iiurlwidth": "800", "format": "json"})
        pages = json.loads(get(q))["query"]["pages"]
        p = next(iter(pages.values()))
        if "imageinfo" not in p:
            raise Exception(f"{fname} is not on Commons (not free) - skipped")
        ii = p["imageinfo"][0]
        meta = ii.get("extmetadata", {})
        lic = meta.get("LicenseShortName", {}).get("value", "").strip()
        artist = re.sub(r"<[^>]+>", "", meta.get("Artist", {}).get("value", "")).strip()
        artist = re.sub(r"\s+", " ", artist)[:90]
        img = Image.open(io.BytesIO(get(ii.get("thumburl") or ii["url"]))).convert("RGB")
        img.thumbnail((800, 800))
        img.save(f"{OUT}/{key}.jpg", quality=82, optimize=True)
        credits[key] = {"artist": artist or "Unknown", "license": lic or "see Commons", "file": fname}
        ok.append(f"{key}: {fname} [{lic}]")
        time.sleep(0.6)
    except Exception as e:
        bad.append(f"{key}: {e}")
json.dump(credits, open(credits_path, "w", encoding="utf-8"), ensure_ascii=False, indent=1, sort_keys=True)
print("OK:\n" + "\n".join(ok))
print("FAILED:\n" + "\n".join(bad))
for i in range(0, len(bad), 6):
    print("::warning::" + "%0A".join(bad[i:i + 6]))
print(f"::notice::Fetched {len(ok)} photos, {len(bad)} failed")
