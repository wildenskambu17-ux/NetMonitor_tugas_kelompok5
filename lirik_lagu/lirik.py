import sys
import time

def jalanin_lirik():
    lirik = [
        ("Ko harus sadar dari sekarang", 0.1),
        ("Terlalu banyak yang ko mau", 0.1),
        ("Sa su ikut ko pu mau", 0.1),
        ("Sampai akhirnya sa sudah rasa cape", 0.1),
        ("Ko tau rasa cape kah tra?", 0.1),
        ("sumpah ko pu kelakuan", 0.1),
    ]

    delay = [0.9, 0.4, 0.3, 0.3, 0.3, 0.2]
    print("\n==Cape==\n")
    time.sleep(2)
    for i, (baris_lagu, delay_karakter) in enumerate(lirik):
        for karakter in baris_lagu :
            print(karakter, end='')
            sys.stdout.flush()
            time.sleep(delay_karakter)
        time.sleep(delay[i])
        print('')
    print("//code by W KAMBU")

jalanin_lirik()