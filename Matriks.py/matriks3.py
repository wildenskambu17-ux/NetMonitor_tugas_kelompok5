#  Fungsi bantu: konversi huruf ↔ angka
 def text_to_numbers(text):
     return [ord(c) - ord('A') for c in text.upper()]
 
 def numbers_to_text(nums):
     return ''.join(chr(n % 26 + ord('A')) for n in nums)
 
 # Pesan plaintext
 P_text = "GOOD"
 
 # Ubah huruf ke angka dan ubah ke matriks 2x2
 P = np.array(text_to_numbers(P_text)).reshape(2, 2)
 
 # Matriks kunci B
 B = np.array([
     [5, 1],
     [6, 2]
 ])

 # Enkripsi: C = (P + B) mod 26
 C = (P + B) % 26

 # Baca hasil ciphertext per kolom (order='F' = baca per kolom)
 ciphertext = numbers_to_text(C.flatten(order='F'))

 # === TAMPILKAN HASIL DENGAN JARAK DAN PEMBATAS ===
 print("[=========== ENKRIPSI MATRIX ===========]\n")
 print("Plaintext  :", P_text)
 print("\nMatrix P :\n", P)
 print("\nMatrix B :\n", B)
 print("\nCiphertext :", ciphertext)
 print("\nMatrix Cipher (C):\n", C)
 print("\n[=======================================]")