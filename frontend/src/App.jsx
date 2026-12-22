
import { useState } from "react";
import { createPayment } from "./services/paymentService";
import { Elements } from "@stripe/react-stripe-js";
import stripePromise from "./stripe";
import CheckoutForm from "./components/CheckoutForm";

function App() {
  const [customerId, setCustomerId] = useState("");
  const [amount, setAmount] = useState("");
  const [currency, setCurrency] = useState("USD");

  const [response, setResponse] = useState(null);
  const [error, setError] = useState("");
  const [loading, setLoading] = useState(false);

  const handleSubmit = async (event) => {
    event.preventDefault();

    setLoading(true);
    setError("");
    setResponse(null);

    try {
      const result = await createPayment({
        customerId,
        amount: Number(amount),
        currency
      });

      setResponse(result);
    } catch (err) {
      setError(err.response?.data?.message || err.message);
    } finally {
      setLoading(false);
    }
  };

  return (
    <div>
      <h1>Cross-Border Payment</h1>

      <form onSubmit={handleSubmit}>
        <div>
          <label>Customer ID</label>
          <input
            value={customerId}
            onChange={(e) => setCustomerId(e.target.value)}
            required
          />
        </div>

        <div>
          <label>Amount</label>
          <input
            type="number"
            min="0.01"
            step="0.01"
            value={amount}
            onChange={(e) => setAmount(e.target.value)}
            required
          />
        </div>

        <div>
          <label>Currency</label>
          <select
            value={currency}
            onChange={(e) => setCurrency(e.target.value)}
          >
            <option value="USD">USD</option>
            <option value="INR">INR</option>
            <option value="EUR">EUR</option>
            <option value="GBP">GBP</option>
            <option value="AUD">AUD</option>
            <option value="CAD">CAD</option>
          </select>
        </div>

        <button type="submit">Continue</button>
      </form>

      {loading && <p>Processing...</p>}

      {error && <p style={{ color: "red" }}>{error}</p>}

      {response && (
        <div>
          <h3>Payment Details</h3>

          <p>Payment ID: {response.paymentId}</p>
          <p>Stripe ID: {response.stripePaymentId}</p>
          <p>CAD Amount: {response.targetAmount}</p>
          <p>Status: {response.status}</p>

          <Elements
            stripe={stripePromise}
            options={{
              clientSecret: response.clientSecret
            }}
          >
            <CheckoutForm />
          </Elements>
        </div>
      )}
    </div>
  );
}

export default App;
