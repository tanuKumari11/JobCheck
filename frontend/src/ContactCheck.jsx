import { useState } from 'react';
import { api } from './api.js';
import Signal from './Signal.jsx';

const ANSWERS = {
  OFFICIAL: ['LOW', 'This is the company’s own domain', 'Anyone can fake a sender name, so also check that the full address is exactly this.'],
  JOB_BOARD: ['MEDIUM', 'This is a job board or a common tool', 'Real and fake recruiters both use it. Check who posted the job.'],
  UNKNOWN: ['MEDIUM', 'We don’t know this one', 'Search for the company yourself, and compare the address with the one on its website.'],
  FREE_EMAIL: ['MEDIUM', 'This is a free email address', 'Anyone can make one in a minute. Ask for a reply from the company’s own address.'],
  BAD_LINK: ['HIGH', 'This link hides where it goes', 'Do not open it or type anything there.'],
  NOT_OFFICIAL: ['HIGH', 'This does not belong to the company', 'It uses or copies a known name, but the domain is not theirs.'],
};

export default function ContactCheck({ server }) {
  const [form, setForm] = useState({ company: '', contact: '' });
  const [answer, setAnswer] = useState(null);
  const [error, setError] = useState('');
  const ready = server === 'ready';

  async function check(e) {
    e.preventDefault();
    setError('');
    setAnswer(null);
    try {
      setAnswer(await api('/api/checks/contact', { method: 'POST', json: form }));
    } catch (err) {
      setError(err.message);
    }
  }

  const [level, title, advice] = answer ? ANSWERS[answer.verdict] : [];
  return (
    <section className="contact" id="contact">
      <form onSubmit={check}>
        <h2>Is that really their email?</h2>
        <p>Fake recruiters use addresses that look almost right. Type the one you were given.</p>
        <label>Company <span>(optional)</span>
          <input value={form.company} maxLength="100" placeholder="Infosys" onChange={(e) => setForm({ ...form, company: e.target.value })} />
        </label>
        <label>Email or website
          <input required value={form.contact} minLength="4" maxLength="300" placeholder="careers@lnfosys.com"
            onChange={(e) => setForm({ ...form, contact: e.target.value })} />
        </label>
        <button className="go" disabled={!ready}>Check address</button>
        {!ready && <p className="hint">This needs the live server.{server === 'waking' && ' It is starting, about a minute.'}</p>}
        {error && <p className="error" role="alert">{error}</p>}
      </form>
      <div className="contact-answer" aria-live="polite">
        <Signal level={level} />
        <div>
          <h3>{title || 'The answer appears here'}</h3>
          <p>{advice || 'Look closely at the example: is the first letter of “lnfosys” an I or an L?'}</p>
          {answer && <p className="domain">{answer.domain}</p>}
          {answer?.official.length > 0 && level !== 'LOW' && <p>Their real {answer.official.length > 1 ? 'domains are' : 'domain is'} <b>{answer.official.join(', ')}</b></p>}
        </div>
      </div>
    </section>
  );
}
