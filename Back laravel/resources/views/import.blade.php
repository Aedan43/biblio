<!doctype html>
<html lang="fr">
<head>
  <meta charset="utf-8" />
  <meta name="viewport" content="width=device-width,initial-scale=1" />
  <title>Import CSV</title>
  <style>
    body{font-family:system-ui,Segoe UI,Roboto,Arial;margin:2rem}
    .card{max-width:680px;margin:0 auto;padding:1rem;border:1px solid #ddd;border-radius:6px}
    label{display:block;margin-bottom:.5rem}
  </style>
</head>
<body>
  <div class="card">
    <h2>Importer Catalogue (CSV)</h2>

    <div>
      <label>Email (bibliothécaire)</label>
      <input id="email" type="email" value="admin@example.com" style="width:100%;padding:.5rem" />
    </div>

    <div style="margin-top:.5rem">
      <label>Mot de passe</label>
      <input id="password" type="password" value="secret" style="width:100%;padding:.5rem" />
    </div>

    <div style="margin-top:1rem">
      <label>Fichier CSV (Excel -> Enregistrer sous CSV)</label>
      <input id="file" type="file" accept=".csv,text/csv" />
    </div>

    <div style="margin-top:1rem">
      <button id="upload">Uploader</button>
    </div>

    <pre id="output" style="white-space:pre-wrap;margin-top:1rem;background:#f7f7f7;padding:1rem;border-radius:6px"></pre>
  </div>

  <script>
    async function login(email, password) {
      const res = await fetch('/api/login', {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({ email, password })
      });
      if (!res.ok) throw new Error('Échec de la connexion');
      const data = await res.json();
      return data.token;
    }

    async function uploadCsv(token, file) {
      const form = new FormData();
      form.append('file', file);

      const res = await fetch('/api/import/books', {
        method: 'POST',
        headers: { 'Authorization': 'Bearer ' + token },
        body: form
      });
      if (!res.ok) {
        const err = await res.json().catch(()=>null);
        throw new Error(err?.message || 'Import échoué');
      }
      return res.json();
    }

    document.getElementById('upload').addEventListener('click', async () => {
      const out = document.getElementById('output');
      out.textContent = 'En cours...';
      const email = document.getElementById('email').value;
      const password = document.getElementById('password').value;
      const fileEl = document.getElementById('file');
      if (!fileEl.files.length) { out.textContent = 'Sélectionner un fichier.'; return; }
      const file = fileEl.files[0];

      try {
        const token = await login(email, password);
        const result = await uploadCsv(token, file);
        out.textContent = JSON.stringify(result, null, 2);
      } catch (err) {
        out.textContent = err.message || String(err);
      }
    });
  </script>
</body>
</html>
