import { useState } from "react";

const API = "http://localhost:8080";

function App() {
  const [url, setUrl] = useState("");
  const [res, setRes] = useState(null);
  const [err, setErr] = useState("");
  const [busy, setBusy] = useState(false);

  async function submit(e) {
    e.preventDefault();
    setErr("");
    setRes(null);
    setBusy(true);
    try {
      const r = await fetch(API + "/api/shorten", {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify({ url: url }),
      });
      const data = await r.json();
      if (r.ok) {
        setRes(data);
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

  return (
    <div style={{ maxWidth: 500, margin: "40px auto" }}>
      <h1>URL Shortener</h1>
      <form onSubmit={submit}>
        <input
          type="text"
          value={url}
          onChange={(e) => setUrl(e.target.value)}
          placeholder="https://example.com/very/long/link"
          style={{ width: "100%", padding: 8, boxSizing: "border-box" }}
        />
        <button type="submit" disabled={busy} style={{ marginTop: 10 }}>
          {label}
        </button>
      </form>
      {errBox}
      {resBox}
    </div>
  );
}

export default App;