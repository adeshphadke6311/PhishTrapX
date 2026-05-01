import pandas as pd
from xgboost import XGBClassifier
from sklearn.model_selection import train_test_split
from sklearn.metrics import accuracy_score
import joblib
import os

from preprocess import build_dataset

dataset_path = "ml/dataset/PhiUSIIL_Phishing_URL_Dataset.csv"

df = pd.read_csv(dataset_path)

print("Loaded dataset shape:", df.shape)

# Build ML features
X, y = build_dataset(df)

print("Generated features:", X.shape)

# Train test split
X_train, X_test, y_train, y_test = train_test_split(X, y, test_size=0.2, random_state=42)

model = XGBClassifier(
    n_estimators=300,
    max_depth=6,
    learning_rate=0.1,
    subsample=0.9,
    colsample_bytree=0.9,
)

print("Training model...")
model.fit(X_train, y_train)

# Accuracy testing
preds = model.predict(X_test)
accuracy = accuracy_score(y_test, preds)

print("Model accuracy:", accuracy)

# Save model
os.makedirs("ml/model", exist_ok=True)
model.save_model("ml/model/phishtrap_xgboost.json")

print("Model saved -> ml/model/phishtrap_xgboost.json")