#!/usr/bin/env python3
"""
Generator lisensi Kasir Pintar (offline).
Install: python -m pip install cryptography
Run: python generate_license.py --device-id "ABCD-EF01-2345-6789" --customer "Toko Sinar Jaya" --key license_private.pem
"""
import argparse, base64, json, secrets, uuid
from pathlib import Path
from cryptography.hazmat.primitives import hashes, serialization
from cryptography.hazmat.primitives.asymmetric import padding

def b64u(data):
    return base64.urlsafe_b64encode(data).decode().rstrip("=")

p = argparse.ArgumentParser()
p.add_argument("--device-id", required=True, help="ID perangkat dari halaman aktivasi")
p.add_argument("--customer", default="-", help="Nama pelanggan/toko untuk catatan")
p.add_argument("--key", default="KasirPintar-license-private.pem", help="File kunci privat rahasia")
a = p.parse_args()
device = a.device_id.strip().upper()
payload = f"{device}|LIFETIME|{uuid.uuid4().hex}".encode()
private_key = serialization.load_pem_private_key(Path(a.key).read_bytes(), password=None)
signature = private_key.sign(payload, padding.PKCS1v15(), hashes.SHA256())
code = b64u(payload) + "." + b64u(signature)
print("\n=== LISENSI KASIR PINTAR ===")
print("Pelanggan :", a.customer)
print("Perangkat :", device)
print("Jenis     : LIFETIME / 1 perangkat")
print("\nKODE AKTIVASI:")
print(code)
Path("lisensi_dibuat.txt").write_text(
    f"Pelanggan: {a.customer}\nPerangkat: {device}\nJenis: LIFETIME\nKode: {code}\n",
    encoding="utf-8"
)
print("\nCatatan tersimpan di lisensi_dibuat.txt")
