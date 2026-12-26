import { useEffect, useState } from 'react';
import { api } from './api.js';
import MarkedText from './MarkedText.jsx';
import Signal from './Signal.jsx';
import { readScreenshot } from './ocr.js';
import samples from './samples.json';
import { HINDI, SAFE_REPLY, VERDICT } from './text.js';

const MIN = 30;
const MAX = 10000;

export default function Checker({ server, user }) {
  const [text, setText] = useState(samples.examples[0].text);
  const [answer, setAnswer] = useState(null); // { text, result, similar }
  const [busy, setBusy] = useState(false);
  const [reading, setReading] = useState(null); // percent done while a screenshot is being read
  const [error, setError] = useState('');
  const ready = server === 'ready';
  const sample = samples.examples.find((s) => s.text === text);

  async function run(request) {
    setBusy(true);
    setError('');
    try {
      setAnswer(await request());
      window.scrollTo({ top: 0, behavior: 'smooth' });
    } catch (e) {
      setError(e.message);
    } finally {
      setBusy(false);
    }
  }

  /** The answers for the samples are saved, so they work even while the free server is asleep. */
  function check(e) {
    e.preventDefault();
    if (sample) {
      setAnswer({ text, result: sample.result, similar: null });
      window.scrollTo({ top: 0, behavior: 'smooth' });
    } else {
      run(() => api('/api/checks', { method: 'POST', json: { text } }));
    }
  }

  function checkPdf(e) {
    const file = e.target.files[0];
    e.target.value = ''; // so that the same file can be chosen again
    if (!file) return;
    const form = new FormData();
    form.append('file', file);
    run(() => api('/api/checks/pdf', { method: 'POST', form }));
  }

  /** The text goes into the box first, because reading a picture can make mistakes that a person should fix. */
  async function readImage(e) {
    const file = e.target.files[0];
    e.target.value = '';
    if (!file) return;
    setReading(0);
    setError('');
    try {
      const found = (await readScreenshot(file, setReading)).slice(0, MAX);
      if (found.length < MIN) throw new Error('No clear text was found. Try a sharper screenshot, or type the message.');
      setText(found);
    } catch (err) {
      setError(err.message || 'This picture could not be read.');
    } finally {
      setReading(null);
    }
  }

  if (answer) {
    return <Answer key={answer.text} answer={answer} user={user} ready={ready}
      onAgain={() => { setAnswer(null); setText(''); }} />;
  }

  const tooShort = text.trim().length < MIN;
  return (
    <section className="hero">
      <form className="phone" onSubmit={check}>
        <p className="sender"><i aria-hidden="true">?</i><b>Unknown recruiter</b></p>
        <label className="bubble">
          <span className="hidden">Job message to check</span>
          <textarea value={text} maxLength={MAX} onChange={(e) => setText(e.target.value)}
            placeholder="Paste the job message here" />
        </label>
        <button className="go" disabled={busy || tooShort || (!sample && !ready)}>
          {busy ? 'Checking…' : 'Check this message'}
        </button>
        {!sample && !ready && <p className="hint">Your own messages need the live server.
          {server === 'waking' ? ' It is starting, about a minute.' : ' It is not available now.'}</p>}
        {text && tooShort && <p className="hint">Paste the whole message, at least {MIN} letters.</p>}
      </form>

      <Signal />

      <div className="pitch">
        <h1>Is this job offer real?</h1>
        <p>Fake recruiters go after freshers. Paste any job message, in English or Hinglish, and see the warning signs in it.</p>
        <p className="label">Try one of these</p>
        <div className="row">
          {samples.examples.map((s) => (
            <button key={s.name} type="button" className="pill" aria-pressed={text === s.text} onClick={() => setText(s.text)}>{s.name}</button>
          ))}
        </div>
        <p className="label">Or bring your own</p>
        <div className="row">
          <label className={`pill file ${reading === null ? '' : 'disabled'}`}>
            {reading === null ? 'Read a screenshot' : `Reading… ${reading}%`}
            <input type="file" accept="image/*" disabled={reading !== null} onChange={readImage} />
          </label>
          <label className={`pill file ${ready && !busy ? '' : 'disabled'}`}>
            Check a PDF offer letter
            <input type="file" accept="application/pdf,.pdf" disabled={!ready || busy} onChange={checkPdf} />
          </label>
        </div>
        {error && <p className="error" role="alert">{error}</p>}
      </div>
    </section>
  );
}

function Answer({ answer, user, ready, onAgain }) {
  const { text, result, similar } = answer;
  const { level, score, warnings, goodSigns } = result;
  const [language, setLanguage] = useState('en');
  const [active, setActive] = useState(-1);
  const [message, setMessage] = useState('');
  const [title, advice] = VERDICT[level][language];
  const words = (s) => (language === 'hi' ? HINDI[s.type] : [s.title, s.reason]);

  async function send(path, done) {
    try {
      await api(path, { method: 'POST', token: user.token, json: { text } });
      setMessage(done);
    } catch (e) {
      setMessage(e.message);
    }
  }

  /** Reads the answer aloud, for people who find listening easier. */
  function speak() {
    speechSynthesis.cancel();
    const speech = new SpeechSynthesisUtterance([title, advice, ...warnings.map((w) => words(w).join('. '))].join('. '));
    speech.lang = language === 'hi' ? 'hi-IN' : 'en-IN';
    speechSynthesis.speak(speech);
  }
  useEffect(() => () => window.speechSynthesis?.cancel(), [language]);

  const shareText = `${VERDICT[level].en[0]} I checked a job message with JobCheck. Warning signs: ${
    warnings.map((w) => w.title).join(', ') || 'none found'}. Never pay to get a job.`;

  async function copyReply() {
    try {
      await navigator.clipboard.writeText(SAFE_REPLY);
      setMessage('Reply copied. Paste it in your chat.');
    } catch {
      setMessage('Copying is blocked here. Please select the text and copy it.');
    }
  }

  return (
    <section className={`hero answer ${level}`}>
      <div className="phone">
        <p className="sender"><i aria-hidden="true">?</i><b>Unknown recruiter</b></p>
        <div className="bubble"><MarkedText text={text} warnings={warnings} active={active} onHover={setActive} /></div>
      </div>

      <Signal level={level} />

      <div className="pitch" lang={language} aria-live="polite">
        <div className="row">
          <button className="pill" onClick={onAgain}>← Check another</button>
          <button className="pill" onClick={() => setLanguage(language === 'en' ? 'hi' : 'en')}>
            {language === 'en' ? 'हिंदी में देखें' : 'Show in English'}
          </button>
        </div>
        <h1>{title}</h1>
        <p>{advice}</p>
        <div className="row">
          {'speechSynthesis' in window && <button className="pill" onClick={speak}>{language === 'hi' ? 'सुनें' : 'Listen'}</button>}
          <a className="pill" href={`https://wa.me/?text=${encodeURIComponent(shareText)}`} target="_blank" rel="noreferrer">
            {language === 'hi' ? 'WhatsApp पर भेजें' : 'Warn a friend on WhatsApp'}
          </a>
        </div>
        <p className="score"><b>{score}</b> {language === 'hi' ? '/ 100 ख़तरे का पैमाना' : 'of 100 on the warning scale'}</p>
        {similar && <p className="similar">A reported message is {similar.percent}% the same as this one{similar.example ? ' (an example report)' : ''}.</p>}
      </div>

      <div className="below">
        {warnings.length > 0 && (
          <ol className="reasons">
            {warnings.map((w, i) => (
              <li key={w.type} className={active === i ? 'on' : ''} onMouseEnter={() => setActive(i)} onMouseLeave={() => setActive(-1)}>
                <b>{i + 1}</b><div lang={language}><h3>{words(w)[0]}</h3><p>{words(w)[1]}</p></div>
              </li>
            ))}
          </ol>
        )}
        {goodSigns.length > 0 && (
          <ul className="reasons good">
            {goodSigns.map((s) => (
              <li key={s.type}><b>✓</b><div lang={language}><h3>{words(s)[0]}</h3><p>{words(s)[1]}</p></div></li>
            ))}
          </ul>
        )}

        <div className="next">
          {level === 'HIGH' ? (
            <div>
              <h2>Already paid?</h2>
              <p>Call <a href="tel:1930"><b>1930</b></a>, India’s cyber fraud helpline, as soon as you can. You can also report it
                at <a href="https://cybercrime.gov.in" target="_blank" rel="noreferrer">cybercrime.gov.in</a>.</p>
            </div>
          ) : (
            <div>
              <h2>Send this reply first</h2>
              <pre>{SAFE_REPLY}</pre>
              <button onClick={copyReply}>Copy reply</button>
            </div>
          )}
          <div>
            <h2>Keep it or warn others</h2>
            {!user && <p><a href="#account">Log in</a> to save this check or report the message.</p>}
            {user?.role === 'DEMO_MODERATOR' && <p>Demo moderators cannot save or report. Make your own account to try it.</p>}
            {user && user.role !== 'DEMO_MODERATOR' && (
              <div className="row">
                <button disabled={!ready} onClick={() => send('/api/my/checks', 'Saved. You can find it under My account.')}>Save this check</button>
                <button disabled={!ready} onClick={() => send('/api/reports', 'Thank you. It will be public after a moderator has read it.')}>Report this message</button>
              </div>
            )}
            {message && <p role="status"><b>{message}</b></p>}
          </div>
        </div>
      </div>
    </section>
  );
}
