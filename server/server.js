const express = require('express');
const app = express();

app.use(express.urlencoded({ extended: true }));

// Usuario fijo (login)
let user = { username: "admin", password: "1234" };

// Base de datos en memoria
let users = [];

// Servidor
app.listen(3000, () => {
    console.log("Servidor corriendo en http://localhost:3000");
});

// =====================
// LOGIN
// =====================

app.get('/', (req, res) => {
    res.send(`
        <h2>Login</h2>
        <form method="POST" action="/login">
            <input name="username" placeholder="Usuario"/>
            <input name="password" type="password" placeholder="Contraseña"/>
            <button type="submit">Login</button>
        </form>
    `);
});

app.post('/login', (req, res) => {
    const { username, password } = req.body;

    if (username === user.username && password === user.password) {
        res.redirect('/dashboard');
    } else {
        res.send("Login incorrecto");
    }
});

// =====================
// DASHBOARD (READ)
// =====================

app.get('/dashboard', (req, res) => {

    let list = users.map((u, i) => `
    <li>
        ${u}
        <a href="/edit/${i}" id="edit-${i}">Editar</a>
        <a href="/delete/${i}" id="delete-${i}">Eliminar</a>
    </li>
`).join('');

    res.send(`
        <h1>Dashboard</h1>

        <form method="POST" action="/add">
            <input name="name" placeholder="Nuevo usuario"/>
            <button>Agregar</button>
        </form>

        <ul>${list}</ul>
    `);
});

// =====================
// CREATE
// =====================

app.post('/add', (req, res) => {
    const { name } = req.body;

    // Validaciones
    if (!name || name.trim() === "") {
        return res.send("Campo vacío");
    }

    if (name.length < 3) {
        return res.send("Nombre inválido (mínimo 3 caracteres)");
    }

    if (name.length > 20) {
        return res.send("Nombre demasiado largo (máximo 20 caracteres)");
    }

    users.push(name);
    res.redirect('/dashboard');
    if (!name) {
        return res.send("Campo vacío");
    }

    if (name.length < 3) {
        return res.send("Nombre inválido (mínimo 3 caracteres)");
    }
});

// =====================
// DELETE
// =====================

app.get('/delete/:id', (req, res) => {
    const id = req.params.id;

    users.splice(id, 1);
    res.redirect('/dashboard');
});

// =====================
// EDIT (FORM)
// =====================

app.get('/edit/:id', (req, res) => {
    const id = req.params.id;
    const name = users[id];

    res.send(`
        <h2>Editar Usuario</h2>
        <form method="POST" action="/update/${id}">
            <input name="name" value="${name}" />
            <button>Actualizar</button>
        </form>
    `);
});

// =====================
// UPDATE
// =====================

app.post('/update/:id', (req, res) => {
    const id = req.params.id;
    const { name } = req.body;

    // Validaciones
    if (!name || name.trim() === "") {
        return res.send("Campo vacío");
    }

    if (name.length < 3) {
        return res.send("Nombre inválido (mínimo 3 caracteres)");
    }

    if (name.length > 20) {
        return res.send("Nombre demasiado largo");
    }

    users[id] = name;
    res.redirect('/dashboard');
});