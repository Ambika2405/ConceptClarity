// Chip toggle
document.querySelectorAll('.chips').forEach(group => {
  group.addEventListener('click', e => {
    const chip = e.target.closest('.chip');
    if (!chip) return;
    group.querySelectorAll('.chip').forEach(c => c.classList.remove('active'));
    chip.classList.add('active');
  });
});

function getSelected(groupId) {
  return document.querySelector(`#${groupId} .chip.active`)?.dataset.value;
}

function setLoading(on) {
  document.getElementById('btnText').classList.toggle('hidden', on);
  document.getElementById('btnLoader').classList.toggle('hidden', !on);
  document.getElementById('submitBtn').disabled = on;
}

function showError(msg) {
  const el = document.getElementById('errorMsg');
  el.textContent = msg;
  el.classList.remove('hidden');
}

function hideError() {
  document.getElementById('errorMsg').classList.add('hidden');
}

function showResult(data) {
  document.getElementById('resultConcept').textContent = data.concept;
  document.getElementById('resultLevel').textContent = data.level;
  document.getElementById('resultType').textContent = data.type.replace('_', ' ');
  document.getElementById('resultText').textContent = data.explanation;
  document.getElementById('resultCard').classList.remove('hidden');
}

function copyResult() {
  const text = document.getElementById('resultText').textContent;
  navigator.clipboard.writeText(text).then(() => {
    const btn = document.querySelector('.copy-btn');
    btn.textContent = '✓ Copied!';
    setTimeout(() => btn.textContent = '⎘ Copy', 2000);
  });
}

async function handleSubmit() {
  hideError();
  document.getElementById('resultCard').classList.add('hidden');

  const concept = document.getElementById('concept').value.trim();
  const level   = getSelected('levelGroup');
  const type    = getSelected('typeGroup');

  if (!concept) { showError('Please enter a concept.'); return; }

  setLoading(true);
  try {
    const API = window.location.port === '5500' ? 'http://localhost:8080' : '';
    const res = await fetch(`${API}/api/concepts/explain`, {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({ concept, level, type })
    });

    if (!res.ok) throw new Error((await res.text()) || `Server error: ${res.status}`);
    showResult(await res.json());
  } catch (err) {
    showError(err.message || 'Something went wrong. Please try again.');
  } finally {
    setLoading(false);
  }
}

// Allow Enter key to submit
document.getElementById('concept').addEventListener('keydown', e => {
  if (e.key === 'Enter') handleSubmit();
});
