from fastapi import FastAPI, HTTPException
from fastapi.middleware.cors import CORSMiddleware
from pydantic import BaseModel
import pandas as pd
import numpy as np
from sklearn.ensemble import RandomForestRegressor
from sklearn.preprocessing import LabelEncoder
import joblib
import mysql.connector
from typing import List
import uvicorn

app = FastAPI(title="Risk Management AI Service")

# Enable CORS
app.add_middleware(
    CORSMiddleware,
    allow_origins=["*"],  # In production, specify your frontend URL
    allow_credentials=True,
    allow_methods=["*"],
    allow_headers=["*"],
)

# Pydantic models
class RiskInput(BaseModel):
    industry: str
    revenue: float
    debt_ratio: float
    current_ratio: float
    credit_score: int
    years_in_business: int

class RiskPrediction(BaseModel):
    risk_score: float
    risk_level: str
    confidence: float

# Global variables for model
model = None
label_encoder = None

def load_data_from_db():
    """Load training data from MySQL database"""
    try:
        connection = mysql.connector.connect(
            host='localhost',
            database='risk_management_db',
            user='root',
            password='chinmayi__06'
        )

        query = """
        SELECT industry, revenue, debt_ratio, current_ratio, 
               credit_score, years_in_business, risk_score 
        FROM risk_assessments
        """

        df = pd.read_sql(query, connection)
        connection.close()

        return df
    except Exception as e:
        print(f"Error loading data: {e}")
        return None

def train_model():
    """Train the Random Forest model"""
    global model, label_encoder

    # Load data
    df = load_data_from_db()
    if df is None or df.empty:
        # Use sample data if database is empty
        df = pd.DataFrame({
            'industry': ['Technology', 'Manufacturing', 'Retail', 'Healthcare', 'Finance'],
            'revenue': [1000000, 2500000, 800000, 1200000, 3000000],
            'debt_ratio': [0.25, 0.45, 0.35, 0.20, 0.30],
            'current_ratio': [2.5, 1.8, 2.1, 3.0, 2.2],
            'credit_score': [750, 680, 710, 780, 720],
            'years_in_business': [5, 10, 8, 12, 15],
            'risk_score': [2.1, 4.2, 3.5, 1.8, 2.8]
        })

    # Encode categorical variables
    label_encoder = LabelEncoder()
    df['industry_encoded'] = label_encoder.fit_transform(df['industry'])

    # Prepare features
    features = ['industry_encoded', 'revenue', 'debt_ratio', 'current_ratio',
                'credit_score', 'years_in_business']
    X = df[features]
    y = df['risk_score']

    # Train model
    model = RandomForestRegressor(n_estimators=100, random_state=42)
    model.fit(X, y)

    # Save model
    joblib.dump(model, 'risk_model.pkl')
    joblib.dump(label_encoder, 'label_encoder.pkl')

def get_risk_level(risk_score: float) -> str:
    """Convert risk score to risk level"""
    if risk_score <= 3.0:
        return "Low"
    elif risk_score <= 6.0:
        return "Medium"
    else:
        return "High"

@app.on_event("startup")
async def startup_event():
    """Initialize the model on startup"""
    train_model()

@app.post("/predict", response_model=RiskPrediction)
async def predict_risk(risk_input: RiskInput):
    """Predict risk score for given input"""
    try:
        # Encode industry
        if risk_input.industry not in label_encoder.classes_:
            industry_encoded = 0
        else:
            industry_encoded = label_encoder.transform([risk_input.industry])[0]

        # Prepare input for prediction
        features = np.array([[
            industry_encoded,
            risk_input.revenue,
            risk_input.debt_ratio,
            risk_input.current_ratio,
            risk_input.credit_score,
            risk_input.years_in_business
        ]])

        # Make prediction
        risk_score = model.predict(features)[0]

        # Calculate confidence (simplified)
        predictions = [est.predict(features)[0] for est in model.estimators_]
        confidence = 1 - (np.std(predictions) / np.mean(predictions))
        confidence = max(0, min(1, confidence))  # Clamp between 0 and 1

        # Get risk level
        risk_level = get_risk_level(risk_score)

        return RiskPrediction(
            risk_score=round(risk_score, 2),
            risk_level=risk_level,
            confidence=round(confidence, 2)
        )

    except Exception as e:
        raise HTTPException(status_code=500, detail=f"Prediction error: {str(e)}")

@app.post("/retrain")
async def retrain_model():
    """Retrain the model with latest data"""
    try:
        train_model()
        return {"message": "Model retrained successfully"}
    except Exception as e:
        raise HTTPException(status_code=500, detail=f"Retraining error: {str(e)}")

@app.get("/health")
async def health_check():
    return {"status": "healthy", "model_loaded": model is not None}

if __name__ == "__main__":
    uvicorn.run(app, host="0.0.0.0", port=8001)
