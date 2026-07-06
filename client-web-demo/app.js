const API = 'http://localhost:8000/api';
const out = document.querySelector('#output');
document.querySelector('#login').addEventListener('click', async () => {
  try {
    const res = await fetch(`${API}/login`, {
      method: 'POST',
      headers: {'Content-Type': 'application/json'},
      body: JSON.stringify({email: email.value, password: password.value})
    });
    const data = await res.json();
    out.textContent = JSON.stringify(data, null, 2);
    if (data.token) {
      const categories = await fetch(`${API}/categories`, {headers:{Authorization:`Bearer ${data.token}`}}).then(r=>r.json());
      out.textContent += '\n\nCategories:\n' + JSON.stringify(categories, null, 2);
    }
  } catch (e) {
    out.textContent = e.message;
  }
});
