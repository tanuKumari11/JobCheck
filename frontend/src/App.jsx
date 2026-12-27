import { useEffect, useState } from 'react';
import { API_URL, api, wait } from './api.js';
import Account from './Account.jsx';
import ContactCheck from './ContactCheck.jsx';
import Checker from './Checker.jsx';
import Quiz from './Quiz.jsx';
import Wall from './Wall.jsx';

const GITHUB = import.meta.env.VITE_GITHUB_URL || 'https://github.com/tanuKumari11';
const LINKEDIN = import.meta.env.VITE_LINKEDIN_URL || 'https://www.linkedin.com/in/tanu-kumari2711';
const SERVER_TEXT = { offline: 'Samples only', waking: 'Server is starting', ready: 'Live' };

/** Free servers sleep when nobody uses them. Asking for /api/health wakes the server up. */
function useServer() {
  const [server, setServer] = useState(API_URL ? 'waking' : 'offline');
  useEffect(() => {
    if (!API_URL) return undefined;
    let stopped = false;
    (async () => {
      for (let attempt = 0; attempt < 100 && !stopped; attempt++) {
        try {
          await api('/api/health');
          if (!stopped) setServer('ready');
          return;
        } catch {
          await wait(4000);
        }
      }
      if (!stopped) setServer('offline');
    })();
    return () => { stopped = true; };
  }, []);
  return server;
}

const currentPage = () => window.location.hash.slice(1) || 'check';

export default function App() {
  const server = useServer();
  const [page, setPage] = useState(currentPage);
  // Kept in memory only: refreshing logs out, but no script can read the token from storage.
  const [user, setUser] = useState(null);

  useEffect(() => {
    const onHash = () => setPage(currentPage());
    window.addEventListener('hashchange', onHash);
    return () => window.removeEventListener('hashchange', onHash);
  }, []);

  useEffect(() => {
    const target = ['contact', 'quiz', 'wall'].includes(page) ? document.getElementById(page) : null;
    if (target) target.scrollIntoView({ behavior: 'smooth' });
    else window.scrollTo(0, 0);
  }, [page]);

  const link = (name, label) => <a href={`#${name}`} aria-current={page === name ? 'page' : undefined}>{label}</a>;
  return (
    <>
      <header className="top">
        <a className="brand" href="#check"><img src="/icon.svg" alt="" width="34" height="34" />JobCheck</a>
        <nav aria-label="Main">
          {link('contact', 'Check email')}{link('quiz', 'Quiz')}{link('wall', 'Reports')}{link('account', user ? 'My account' : 'Log in')}
        </nav>
        <span className={`server ${server}`} role="status">{SERVER_TEXT[server]}</span>
      </header>

      <main>
        {/* Hidden instead of removed, so that a result is still there after logging in */}
        <div hidden={page === 'account'}>
          <Checker server={server} user={user} />
          <ContactCheck server={server} />
          <Quiz />
          <Wall server={server} user={user} />
        </div>
        {page === 'account' && <Account server={server} user={user} setUser={setUser} />}
      </main>

      <footer className="end">
        <p>JobCheck looks for known warning signs. It can be wrong, so always confirm with the company itself.</p>
        <p>Built by Tanu Kumari with Java, Spring Boot, MySQL and React.</p>
        <p className="row">
          <a href={GITHUB} target="_blank" rel="noreferrer">GitHub</a>
          <a href={LINKEDIN} target="_blank" rel="noreferrer">LinkedIn</a>
          {API_URL && <a href={`${API_URL}/swagger-ui.html`} target="_blank" rel="noreferrer">API docs</a>}
        </p>
      </footer>
    </>
  );
}
