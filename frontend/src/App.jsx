import { useState } from "react";
import "./App.css";

function App() {
  const [expenseText, setExpenseText] = useState("");
  const [showResult, setShowResult] = useState(false);

  const [amount, setAmount] = useState("");
  const [people, setPeople] = useState("");

  const calculateSplit = () => {
    if (!expenseText.trim()) {
      alert("Please describe the expense first.");
      return;
    }

    setShowResult(true);
  };

  const perPerson =
    amount && people && Number(people) > 0
      ? Number(amount) / Number(people)
      : 0;

  const history = [
    {
      icon: "🚆",
      title: "Train Tickets",
      amount: "₹3,000",
      details: "Paid by You • Split between 6 people",
    },
    {
      icon: "🏨",
      title: "Hotel",
      amount: "₹8,000",
      details: "Paid by Friend B • Split between 6 people",
    },
    {
      icon: "🍽️",
      title: "Dinner",
      amount: "₹1,200",
      details: "Paid by Friend C • Split between 4 people",
    },
    {
      icon: "🚕",
      title: "Cab",
      amount: "₹600",
      details: "Paid by Friend E • Split between 3 people",
    },
  ];

  return (
    <div className="app">
      <header className="navbar">
        <div className="brand">
          <div className="logo">₹</div>
          <div>
            <h1>Expense Splitter</h1>
            <p>Split smarter. Settle easier.</p>
          </div>
        </div>

        <button className="profile-button">👤 You</button>
      </header>

      <main className="container">
        <section className="hero">
          <span className="tag">✨ Smart Expense Management</span>

          <h2>Tell us what happened</h2>

          <p className="subtitle">
            Describe your group expense naturally and let the app organize the
            mess.
          </p>

          <textarea
            value={expenseText}
            onChange={(event) => setExpenseText(event.target.value)}
            placeholder="Example: I paid ₹1200 for dinner. B, C and D shared it, but E didn't eat."
          />

          <div className="action-row">
            <span>
              {expenseText.length > 0
                ? `${expenseText.length} characters entered`
                : "Describe your expense in simple words"}
            </span>

            <button className="analyze-button" onClick={calculateSplit}>
              Analyze Expense ✨
            </button>
          </div>

          {showResult && (
            <div className="result-card">
              <div className="result-icon">💸</div>

              <div className="result-content">
                <span className="result-label">SETTLEMENT RESULT</span>
                <h3>Friend E should pay you ₹1,500</h3>
                <p>
                  Your expenses can be simplified into fewer transactions.
                </p>
              </div>

              <div className="transaction-badge">
                <strong>1</strong>
                <span>Transaction</span>
              </div>
            </div>
          )}
        </section>

        <section className="dashboard">
          <div className="history-section card">
            <div className="section-heading">
              <div>
                <span className="section-icon">📜</span>
                <h2>Recent History</h2>
              </div>

              <button className="view-all">View all →</button>
            </div>

            <div className="history-list">
              {history.map((item, index) => (
                <div className="history-item" key={index}>
                  <div className="expense-icon">{item.icon}</div>

                  <div className="expense-info">
                    <h3>{item.title}</h3>
                    <p>{item.details}</p>
                  </div>

                  <strong>{item.amount}</strong>
                </div>
              ))}
            </div>
          </div>

          <div className="calculator-section card">
            <div className="section-heading">
              <div>
                <span className="section-icon">🧮</span>
                <h2>Quick Calculator</h2>
              </div>
            </div>

            <label>Total Expense</label>
            <div className="input-with-symbol">
              <span>₹</span>
              <input
                type="number"
                value={amount}
                onChange={(event) => setAmount(event.target.value)}
                placeholder="1200"
              />
            </div>

            <label>Number of People</label>
            <input
              className="calculator-input"
              type="number"
              min="1"
              value={people}
              onChange={(event) => setPeople(event.target.value)}
              placeholder="4"
            />

            <div className="calculation-result">
              <span>Each person pays</span>
              <strong>₹{perPerson.toFixed(2)}</strong>
            </div>

            <p className="formula">
              {amount && people && Number(people) > 0
                ? `₹${amount} ÷ ${people} people`
                : "Enter an amount and number of people"}
            </p>
          </div>
        </section>

        <section className="balance-section card">
          <div className="section-heading">
            <div>
              <span className="section-icon">📊</span>
              <h2>Current Balances</h2>
            </div>
          </div>

          <div className="balance-grid">
            <div className="balance-card positive">
              <span>You should receive</span>
              <strong>+₹1,500</strong>
            </div>

            <div className="balance-card negative">
              <span>Friend B owes</span>
              <strong>-₹500</strong>
            </div>

            <div className="balance-card negative">
              <span>Friend C owes</span>
              <strong>-₹1,000</strong>
            </div>
          </div>
        </section>
      </main>
    </div>
  );
}

export default App;
