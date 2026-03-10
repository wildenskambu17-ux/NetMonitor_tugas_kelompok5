import numpy as np
import string as str 

Huruf = list (str.ascii_uppercase)

a = np.matrix("3 17 4 2 9 ; 4 15 16 19 21 ; 5 7 1 14 6 ; 10 8 3 11 12 ; 13 18 20 22 23")
b = np.matrix ("7;4;11;11;14")

c = a*b
modulus = 26

d = np.mod(c,modulus)

def ubah(x):
    return Huruf [x]
konverter = np.vectorize(ubah)
Huruf_matrix = konverter(d)
angka_matrix = konverter (d)

print("")
print("[====================]")
print("====[enkripsi HELLO====]")
print("[====================]")
print("")
print("Matrix A :")
print(a)
print("")
print("Matrix p:")

# Hasil kali tiap baris
hasil_per_baris = [np.prod(a[i, :]) for i in range(a.shape[0])]

print("\nHasil kali tiap baris:")
for i, h in enumerate(hasil_per_baris, start=1):
    print(f"Baris {i}: {h}")

# Jumlah total dari semua hasil baris
total = sum(hasil_per_baris)
print(f"\nJumlah total dari semua hasil kali baris: {total}")