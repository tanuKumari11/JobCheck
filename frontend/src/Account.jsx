import { useCallback, useEffect, useState } from 'react';
import { api } from './api.js';
import Signal from './Signal.jsx';
import { SHORT } from './text.js';

export default function Account({ server, user, setUser }) {
  if (server !== 'ready') {
    return (
      <section className="account">
        <h1>My account</h1>
        <p>{server === 'waking' ? 'The live server is starting. This page opens by itself in about a minute.'
          : 'The live server is not available now. Samples, the quiz and the reports still work.'}</p>
      </section>
    );
  }
  if (!user) return <Login onLogin={setUser} />;
  return (
    <section className="account">
      <div className="row between">
        <h1>Hello, {user.username}</h1>
        <button onClick={() => setUser(null)}>Log out</button>
      </div>
      {user.role === 'USER' ? <Saved token={user.token} /> : <Moderation user={user} />}
    </section>
  );
}

function Login({ onLogin }) {
  const [isNew, setIsNew] = useState(true);
  const [form, setForm] = useState({ username: '', password: '' });
  const [error, setError] = useState('');

  async function login(path, json) {
    setError('');
    try {
      onLogin(await api(path, { method: 'POST', json }));
    } catch (e) {
      setError(e.message);
    }
  }

  return (
    <section className="account login">
      <form onSubmit={(e) => { e.preventDefault(); login(isNew ? '/api/auth/register' : '/api/auth/login', form); }}>
        <h1>{isNew ? 'Make an account' : 'Log in'}</h1>
        <p>Save your checks and report fake jobs. No email or phone number is needed.</p>
        <label>Username
          <input required maxLength="30" autoComplete="username" value={form.username}
            onChange={(e) => setForm({ ...form, username: e.target.value })} />
        </label>
        <label>Password{isNew && ', at least 8 letters'}
          <input required type="password" minLength={isNew ? 8 : undefined} maxLength="72"
            autoComplete={isNew ? 'new-password' : 'current-password'} value={form.password}
            onChange={(e) => setForm({ ...form, password: e.target.value })} />
        </label>
        {error && <p className="error" role="alert">{error}</p>}
        <div className="row">
          <button className="go">{isNew ? 'Make account' : 'Log in'}</button>
          <button type="button" className="link" onClick={() => { setIsNew(!isNew); setError(''); }}>
            {isNew ? 'I have an account' : 'I am new here'}
          </button>
        </div>
      </form>
      <div className="demo">
        <h2>Just looking around?</h2>
        <p>Try the moderator’s job: read example reports, then approve or reject them. No password needed.</p>
        <button onClick={() => login('/api/auth/demo-moderator', {})}>Enter as demo moderator</button>
      </div>
    </section>
  );
}

function Saved({ token }) {
  const [checks, setChecks] = useState(null);
  const [error, setError] = useState('');

  useEffect(() => {
    api('/api/my/checks', { token }).then(setChecks).catch((e) => setError(e.message));
  }, [token]);

  async function remove(id) {
    try {
      await api(`/api/my/checks/${id}`, { method: 'DELETE', token });
      setChecks((all) => all.filter((c) => c.id !== id));
    } catch (e) {
      setError(e.message);
    }
  }

  return (
    <>
      <h2>Saved checks</h2>
      {error && <p className="error" role="alert">{error}</p>}
      {checks?.length === 0 && <p>Nothing saved yet. <a href="#check">Check a message</a>, then choose “Save this check”.</p>}
      <ul className="list">
        {checks?.map((c) => (
          <li key={c.id}>
            <Signal small level={c.level} />
            <div><p>{c.text}</p><small>{c.score} of 100, {new Date(c.createdAt).toLocaleDateString('en-IN')}</small></div>
            <button onClick={() => remove(c.id)}>Delete</button>
          </li>
        ))}
      </ul>
    </>
  );
}

function Moderation({ user }) {
  const { token, role } = user;
  const [reports, setReports] = useState(null);
  const [logs, setLogs] = useState([]);
  const [error, setError] = useState('');

  const load = useCallback(() => {
    api('/api/moderation/reports', { token }).then(setReports).catch((e) => setError(e.message));
    api('/api/moderation/log', { token }).then(setLogs).catch((e) => setError(e.message));
  }, [token]);
  useEffect(load, [load]);

  async function decide(id, approve) {
    setError('');
    try {
      await api(`/api/moderation/reports/${id}`, { method: 'PATCH', token, json: { approve } });
    } catch (e) {
      setError(e.message);
    }
    load();
  }

  return (
    <>
      <h2>Waiting for a decision</h2>
      <p>Approved reports appear under Reported messages. {role === 'DEMO_MODERATOR' && 'You see examples only; real reports stay private.'}</p>
      {error && <p className="error" role="alert">{error}</p>}
      {reports?.length === 0 && <p><b>All done.</b> There is nothing left to read.</p>}
      <ul className="list">
        {reports?.map((r) => (
          <li key={r.id}>
            <div><p>{r.text}</p><small>{r.score} of 100. {r.signals.map((s) => SHORT[s]).join(', ') || 'No warning signs'}</small></div>
            <div className="row">
              <button className="scam" onClick={() => decide(r.id, true)}>Approve as scam</button>
              <button onClick={() => decide(r.id, false)}>Reject</button>
            </div>
          </li>
        ))}
      </ul>
      {logs.length > 0 && <h2>Latest decisions</h2>}
      <ul className="log">
        {logs.map((l) => <li key={l.id}><b>{l.username}</b> {l.action} <small>{new Date(l.createdAt).toLocaleString('en-IN')}</small></li>)}
      </ul>
    </>
  );
}
