import { useState } from 'react';
import MarkedText from './MarkedText.jsx';
import Signal from './Signal.jsx';
import samples from './samples.json';

const QUESTIONS = samples.quiz;

export default function Quiz() {
  const [number, setNumber] = useState(0);
  const [guess, setGuess] = useState(null); // true means "scam"
  const [points, setPoints] = useState(0);
  const question = QUESTIONS[number];

  if (!question) {
    return (
      <section className="quiz" id="quiz">
        <div className="quiz-side">
          <h2>You got {points} of {QUESTIONS.length} right</h2>
          <p>{points === QUESTIONS.length ? 'Nobody will fool you easily.' : 'Scammers count on people being in a hurry. Read once more before you reply.'}</p>
          <button onClick={() => { setNumber(0); setPoints(0); setGuess(null); }}>Play again</button>
        </div>
      </section>
    );
  }

  const answered = guess !== null;
  const right = guess === question.scam;
  const answer = (value) => {
    setGuess(value);
    if (value === question.scam) setPoints(points + 1);
  };
  const { warnings, goodSigns } = question.result;
  const why = question.scam ? warnings : goodSigns;

  return (
    <section className="quiz" id="quiz">
      <div className="quiz-side">
        <h2>Can you spot the fake?</h2>
        <p>Message {number + 1} of {QUESTIONS.length}. You have {points} right.</p>
        {!answered && (
          <div className="row">
            <button className="scam" onClick={() => answer(true)}>It’s a scam</button>
            <button className="real" onClick={() => answer(false)}>It’s real</button>
          </div>
        )}
        {answered && (
          <div aria-live="polite">
            <h3>{right ? 'Correct.' : 'Not this time.'} {question.scam ? 'This is a scam.' : 'This one is normal.'}</h3>
            {why.length > 0
              ? <ul>{why.map((s) => <li key={s.type}><b>{s.title}.</b> {s.reason}</li>)}</ul>
              : <p>It asks for nothing risky and does not hurry you.</p>}
            <button onClick={() => { setNumber(number + 1); setGuess(null); }}>
              {number + 1 < QUESTIONS.length ? 'Next message' : 'See my result'}
            </button>
          </div>
        )}
      </div>
      <div className="quiz-card">
        <div className="bubble">
          {answered && question.scam ? <MarkedText text={question.text} warnings={warnings} /> : question.text}
        </div>
        <Signal small level={answered ? (question.scam ? 'HIGH' : 'LOW') : null} />
      </div>
    </section>
  );
}
