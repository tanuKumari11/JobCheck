import { useEffect, useState } from 'react';
import { api } from './api.js';
import samples from './samples.json';
import { SHORT } from './text.js';

/** Used until the server answers. */
const SAVED = (() => {
  const totals = {};
  samples.reports.forEach((r) => r.signals.forEach((s) => { totals[s] = (totals[s] || 0) + 1; }));
  return {
    list: { reports: samples.reports, page: 0, totalPages: 1 },
    stats: {
      reports: samples.reports.length,
      tricks: Object.entries(totals).map(([trick, total]) => ({ trick, total })).sort((a, b) => b.total - a.total),
    },
  };
})();

const EMPTY = { search: '', trick: '' };

export default function Wall({ server, user }) {
  const [typed, setTyped] = useState('');
  const [filter, setFilter] = useState(EMPTY);
  const [page, setPage] = useState(0);
  const [data, setData] = useState(SAVED);
  const [error, setError] = useState('');

  useEffect(() => {
    if (server !== 'ready') return undefined;
    let old = false; // ignore a slow answer if the page has changed since
    Promise.all([api(`/api/reports?${new URLSearchParams({ page, search: filter.search, ...(filter.trick && { trick: filter.trick }) })}`), api('/api/stats')])
      .then(([list, stats]) => { if (!old) { setData({ list, stats }); setError(''); } })
      .catch((e) => { if (!old) setError(e.message); });
    return () => { old = true; };
  }, [server, page, filter]);

  function show(next) {
    setPage(0);
    setFilter(next);
  }

  async function vote(id) {
    try {
      const { votes } = await api(`/api/reports/${id}/votes`, { method: 'POST', token: user.token });
      setData((d) => ({ ...d, list: { ...d.list, reports: d.list.reports.map((r) => (r.id === id ? { ...r, votes } : r)) } }));
      setError('');
    } catch (e) {
      setError(e.message);
    }
  }
  const canVote = user && user.role !== 'DEMO_MODERATOR';

  const { list, stats } = data;
  const most = stats.tricks[0]?.total || 1;
  return (
    <section className="wall" id="wall">
      <h2>Tricks they use most</h2>
      <p>Counted from {stats.reports} approved {stats.reports === 1 ? 'report' : 'reports'}{list.reports.some((r) => r.example) && ', including examples written for this demo'}.</p>
      <ul className="tricks">
        {stats.tricks.slice(0, 6).map((t) => (
          <li key={t.trick}><span>{SHORT[t.trick]}</span><i style={{ width: `${(t.total / most) * 100}%` }} /><b>{t.total}</b></li>
        ))}
      </ul>

      <h2>Reported messages</h2>
      <form className="search" onSubmit={(e) => { e.preventDefault(); show({ ...filter, search: typed.trim() }); }}>
        <input aria-label="Search reports" value={typed} maxLength="100" placeholder="Search, for example laptop"
          disabled={server !== 'ready'} onChange={(e) => setTyped(e.target.value)} />
        <select aria-label="Trick" value={filter.trick} disabled={server !== 'ready'}
          onChange={(e) => show({ search: typed.trim(), trick: e.target.value })}>
          <option value="">Every trick</option>
          {Object.entries(SHORT).map(([key, name]) => <option key={key} value={key}>{name}</option>)}
        </select>
        <button disabled={server !== 'ready'}>Search</button>
      </form>
      {list.reports.length === 0 && <p>No report matches. <button className="link" onClick={() => { setTyped(''); show(EMPTY); }}>Show all</button></p>}
      {error && <p className="error" role="alert">{error}</p>}
      <div className="cards">
        {list.reports.map((r) => (
          <article key={r.id}>
            <p>{r.text}</p>
            <footer>{r.example && <span>Example</span>}{r.signals.slice(0, 3).map((s) => <b key={s}>{SHORT[s]}</b>)}</footer>
            {canVote
              ? <button onClick={() => vote(r.id)}>I got this too{r.votes > 0 && ` (${r.votes})`}</button>
              : r.votes > 0 && <small>{r.votes} {r.votes === 1 ? 'person' : 'people'} got this too</small>}
          </article>
        ))}
      </div>
      {list.totalPages > 1 && (
        <div className="row">
          <button disabled={page === 0} onClick={() => setPage(page - 1)}>Newer</button>
          <span>Page {page + 1} of {list.totalPages}</span>
          <button disabled={page + 1 >= list.totalPages} onClick={() => setPage(page + 1)}>Older</button>
        </div>
      )}
    </section>
  );
}
