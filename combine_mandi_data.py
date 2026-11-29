from pathlib import Path
import pandas as pd

source = Path("data/mandi")
output = Path("data/processed")
output.mkdir(parents=True, exist_ok=True)

files = {
    "Brinjal.csv": "Brinjal",
    "GreenChilli.csv": "Green Chilli",
    "Onion.csv": "Onion",
    "Potato.csv": "Potato",
    "Tomato.csv": "Tomato",
}

frames = []

for filename, commodity in files.items():
    path = source / filename

    if not path.exists():
        raise FileNotFoundError(f"Missing file: {path}")

    df = pd.read_csv(path)

    df = df.rename(columns={
        "Date": "date",
        "Modal Price (₹)": "modal_price",
        "Min Price (₹)": "min_price",
        "Max Price (₹)": "max_price",
        "Change (₹)": "price_change"
    })

    df["date"] = pd.to_datetime(
        df["date"], format="%d/%m/%Y", errors="coerce"
    )

    for column in ["modal_price", "min_price", "max_price", "price_change"]:
        df[column] = pd.to_numeric(df[column], errors="coerce")

    df["commodity"] = commodity

    # Keep the original change value and calculate a separate
    # change from the previous available observation.
    df = df.sort_values("date")
    df["calculated_change"] = df["modal_price"].diff()

    frames.append(df)

combined = pd.concat(frames, ignore_index=True)

combined = combined.dropna(
    subset=["date", "modal_price", "min_price", "max_price"]
)

combined = combined.drop_duplicates(
    subset=["commodity", "date"], keep="last"
)

combined = combined.sort_values(
    ["commodity", "date"]
).reset_index(drop=True)

combined["date"] = combined["date"].dt.strftime("%Y-%m-%d")

destination = output / "mandi_prices_combined.csv"
combined.to_csv(destination, index=False)

print("\nDATASET CREATED SUCCESSFULLY")
print("Output:", destination)
print("Total records:", len(combined))
print("\nRecords by commodity:")
print(combined.groupby("commodity").size())
print("\nColumns:", list(combined.columns))
print("\nSample records:")
print(combined.head(10).to_string(index=False))
