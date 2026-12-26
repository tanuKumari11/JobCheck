const NAMES = { HIGH: 'Red light: high risk', MEDIUM: 'Yellow light: some risk', LOW: 'Green light: low risk' };

/** A traffic signal. With no level, all lights are off. */
export default function Signal({ level, small }) {
  return (
    <div className={`signal ${level || 'off'} ${small ? 'small' : ''}`} role="img" aria-label={NAMES[level] || 'Signal is off'}>
      <i /><i /><i />
    </div>
  );
}
