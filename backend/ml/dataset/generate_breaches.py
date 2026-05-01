import csv
import random
from faker import Faker

fake = Faker()

sources = [
    "LinkedIn", "Facebook", "Paytm", "Zomato", "BigBasket", "Dominos",
    "Hotstar", "Twitch", "Netflix", "Amazon", "Udemy", "Swiggy",
    "Canva", "DropBox", "Adobe", "PhonePe", "Airtel", "Flipkart"
]

def generate_csv(filename="breaches.csv", count=2000000):

    with open(filename, mode="w", newline="", encoding="utf-8") as file:
        writer = csv.writer(file)
        writer.writerow(["email", "username", "password", "hash", "source", "leaked_date"])

        for _ in range(count):
            email = fake.email()
            username = email.split("@")[0]
            password = fake.password()
            hash_value = fake.sha1()
            source = random.choice(sources)
            year = random.choice(range(2010, 2024))
            
            writer.writerow([email, username, password, hash_value, source, year])

    print(f"Generated {count} rows in {filename}")

if __name__ == "__main__":
    generate_csv()