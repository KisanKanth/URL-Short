import { useState, useEffect } from "react";   // CHANGED: added useEffect

const API = "http://localhost:8080";

function App() {
  const [url, setUrl] = useState("");
  const [days, setDays] = useState("");          // NEW
  const [res, setRes] = useState(null);
  const [err, setErr] = useState("");
  const [busy, setBusy] = useState(false);
  const [links, setLinks] = useState([]);        // NEW

  // NEW: fetch all links from the backend
  async function load() {
    try {
      const r = await fetch(API + "/api/links");
      const data = await r.json();
      setLinks(data);
    } catch (ex) {
      setErr("cannot reach the server");
    }
  }

  // NEW: run load() once, when the page first appears
  useEffect(() => {
    load();
  }, []);

  async function submit(e) {
    e.preventDefault();
    setErr("");
    setRes(null);
    setBusy(true);

    const body = { url: url };                   // CHANGED: build the body first
    if (days !== "") {                           // NEW
      body.days = Number(days);                  // NEW
    }

    try {
      const r = await fetch(API + "/api/shorten", {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify(body),              // CHANGED
      });
      const data = await r.json();
      if (r.ok) {
        setRes(data);
        await load();                            // NEW: refresh the table
      } else if (data.error) {
        setErr(data.error);
      } else {
        setErr("something went wrong");
      }
    } catch (ex) {
      setErr("cannot reach the server");
    }
    setBusy(false);
  }

  function copy() {
    navigator.clipboard.writeText(res.shortUrl);
  }

  let errBox = null;
  if (err !== "") {
    errBox = <p style={{ color: "red" }}>{err}</p>;
  }

  let resBox = null;
  if (res !== null) {
    resBox = (
      <div style={{ marginTop: 20 }}>
        <a href={res.shortUrl} target="_blank" rel="noreferrer">
          {res.shortUrl}
        </a>
        <button onClick={copy} style={{ marginLeft: 10 }}>
          Copy
        </button>
      </div>
    );
  }

  let label = "Shorten";
  if (busy) {
    label = "Working...";
  }

  // NEW: build one table row per link
  const rows = [];
  for (let i = 0; i < links.length; i++) {
    const l = links[i];

    let exp = "never";
    if (l.expires !== null) {
      exp = l.expires.replace("T", " ").slice(0, 16);
      if (new Date(l.expires) < new Date()) {
        exp = exp + " (expired)";
      }
    }

    rows.push(
      <tr key={l.code}>
        <td>
          <a href={l.shortUrl} target="_blank" rel="noreferrer">
            {l.code}
          </a>
        </td>
        <td
          style={{
            maxWidth: 220,
            overflow: "hidden",
            textOverflow: "ellipsis",
            whiteSpace: "nowrap",
          }}
        >
          {l.longUrl}
        </td>
        <td>{l.clicks}</td>
        <td>{exp}</td>
      </tr>
    );
  }

  // NEW: table, or a message when there are no links
  let table = <p>No links yet.</p>;
  if (links.length > 0) {
    table = (
      <table style={{ width: "100%", textAlign: "left", marginTop: 10 }}>
        <thead>
          <tr>
            <th>Code</th>
            <th>Original URL</th>
            <th>Clicks</th>
            <th>Expires</th>
          </tr>
        </thead>
        <tbody>{rows}</tbody>
      </table>
    );
  }

  return (
    <div style={{ maxWidth: 700, margin: "40px auto", padding: "0 10px" }}>
      <h1>URL Shortener</h1>
      <form onSubmit={submit}>
        <input
          type="text"
          value={url}
          onChange={(e) => setUrl(e.target.value)}
          placeholder="https://example.com/very/long/link"
          style={{ width: "100%", padding: 8, boxSizing: "border-box" }}
        />
        <input                                                   // NEW: days box
          type="number"
          value={days}
          onChange={(e) => setDays(e.target.value)}
          placeholder="Expires in days (optional)"
          style={{ width: 220, padding: 8, marginTop: 10 }}
        />
        <button
          type="submit"
          disabled={busy}
          style={{ marginTop: 10, marginLeft: 10 }}
        >
          {label}
        </button>
      </form>
      {errBox}
      {resBox}

      <h2 style={{ marginTop: 40 }}>Your links</h2>              {/* NEW */}
      <button onClick={load}>Refresh</button>                    {/* NEW */}
      {table}                                                    {/* NEW */}
    </div>
  );
}

export default App;