# filename: services/breach_local.py
import csv
import random

DATASET_PATH = "datasets/breaches.csv"   # we will upload here

def search_local_breaches(query: str):
    results = []

    with open(DATASET_PATH, mode="r", encoding="utf-8") as file:
        reader = csv.DictReader(file)

        for row in reader:
            if query.lower() in row["email"].lower() or \
               query.lower() in row["username"].lower() or \
               query.lower() in row["password"].lower():
                results.append(row)

    # Return Max 10 random subset for realistic effect
    random.shuffle(results)
    return results[:10] if results else []