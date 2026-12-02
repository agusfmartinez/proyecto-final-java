// Direcciones de la API
const URL_API = "http://localhost:8080/empleados";
const URL_ROLES = "http://localhost:8080/roles";
const URL_LICENCIAS = "http://localhost:8080/licencias";
const URL_AUTH = "http://localhost:8080/auth";

// ---------------------------------------------------------------
// Sesión: { token, email, rol } guardada en localStorage para que
// sobreviva a recargar la página. null = no hay nadie logueado.
// ---------------------------------------------------------------
let sesion = leerSesion();

function leerSesion() {
  try {
    return JSON.parse(localStorage.getItem("sesion"));
  } catch (e) {
    return null;
  }
}

// Headers para los fetch protegidos: agrega "Authorization: Bearer <token>"
// si hay sesión, y "Content-Type" si se manda un cuerpo JSON.
function armarHeaders(conJson) {
  const headers = {};
  if (conJson) {
    headers["Content-Type"] = "application/json";
  }
  if (sesion) {
    headers["Authorization"] = "Bearer " + sesion.token;
  }
  return headers;
}

// Elementos de la página
const lista = document.getElementById("lista");
const mensaje = document.getElementById("mensaje");
const formulario = document.getElementById("formulario");
const tituloFormulario = document.getElementById("titulo-formulario");
const botonCancelar = document.getElementById("btn-cancelar");
const campoId = document.getElementById("id");
const campoLegajo = document.getElementById("legajo");
const campoNombre = document.getElementById("nombre");
const campoApellido = document.getElementById("apellido");
const campoCuil = document.getElementById("cuil");
const campoRol = document.getElementById("rol");
const busquedaApellido = document.getElementById("busqueda-apellido");
const filtroRol = document.getElementById("filtro-rol");

// Empleados que trajo la API (se usan para completar el formulario al editar)
let empleados = [];

// ---------------------------------------------------------------
// Mensajes en pantalla
// ---------------------------------------------------------------
function mostrarMensaje(texto, esError) {
  mensaje.textContent = texto;
  mensaje.className = esError ? "mensaje error" : "mensaje exito";
  mensaje.hidden = false;
  setTimeout(() => mensaje.hidden = true, 4000);
}

// fetch NO considera error un 400 o un 404: la promesa se cumple igual.
// Por eso se revisa response.ok. Nuestra API responde los errores como
// JSON { "error": "mensaje" }: se lee ese campo y se lanza para que lo tome catch.
function leerRespuesta(response) {
  // 401 estando logueado = el token venció (dura 1 hora) o ya no sirve:
  // se cierra la sesión para que el usuario vuelva a ingresar
  if (response.status === 401 && sesion) {
    cerrarSesion();
    throw new Error("Tu sesión venció. Volvé a iniciar sesión.");
  }
  if (!response.ok) {
    return response.json()
      .catch(() => ({ error: "Error " + response.status }))
      .then(cuerpo => {
        throw new Error(cuerpo.error);
      });
  }
  return response;
}

// ---------------------------------------------------------------
// GET roles: completa el select del formulario y el filtro
// ---------------------------------------------------------------
function cargarRoles() {
  fetch(URL_ROLES)
    .then(leerRespuesta)
    .then(response => response.json())
    .then(roles => {
      let opcionesFormulario = `<option value="">Sin rol</option>`;
      let opcionesFiltro = `<option value="">Todos</option>`;

      // El formulario manda el id del rol; el filtro usa el nombre
      // (GET /empleados/rol/{nombre})
      roles.forEach(r => {
        opcionesFormulario += `<option value="${r.id}">${r.nombre}</option>`;
        opcionesFiltro += `<option value="${r.nombre}">${r.nombre}</option>`;
      });

      campoRol.innerHTML = opcionesFormulario;
      filtroRol.innerHTML = opcionesFiltro;
    })
    .catch(error => mostrarMensaje(error.message, true));
}

// ---------------------------------------------------------------
// GET empleados: todos, los que coinciden con el apellido buscado,
// o los del rol elegido en el filtro
// ---------------------------------------------------------------
function cargarEmpleados() {
  let url = URL_API;

  // encodeURIComponent convierte espacios y tildes para que viajen bien en la URL
  if (busquedaApellido.value.trim() !== "") {
    url = URL_API + "?apellido=" + encodeURIComponent(busquedaApellido.value.trim());
  } else if (filtroRol.value !== "") {
    url = URL_API + "/rol/" + encodeURIComponent(filtroRol.value);
  }

  fetch(url)
    .then(leerRespuesta)
    .then(response => response.json())
    .then(datos => {
      empleados = datos;
      mostrarEmpleados();
    })
    .catch(error => mostrarMensaje(error.message, true));
}

function mostrarEmpleados() {
  if (empleados.length === 0) {
    lista.innerHTML = "<p>No hay empleados para mostrar.</p>";
    return;
  }

  let html = "";

  empleados.forEach(e => {
    // El rol puede venir null si el empleado no tiene uno asignado
    const rol = e.rol ? e.rol.nombre : "Sin rol";

    html += `
      <article class="tarjeta">
        <h3>${e.nombreCompleto}</h3>
        <p class="rol">${rol}</p>
        <p class="legajo">Legajo ${e.legajo}</p>
        <p>CUIL: ${e.cuil}</p>
        <p>${e.email}</p>
        <div class="acciones">
          <button class="solo-admin" onclick="editarEmpleado(${e.id})">Editar</button>
          <button class="secundario solo-logueado" onclick="verLicencias(${e.id})">Licencias</button>
          <button class="peligro solo-admin" onclick="eliminarEmpleado(${e.id})">Eliminar</button>
        </div>
      </article>
    `;
  });

  lista.innerHTML = html;
}

// La API no combina búsqueda y filtro en un mismo pedido:
// al usar uno, se limpia el otro para que el listado no confunda.
busquedaApellido.addEventListener("input", function () {
  filtroRol.value = "";
  cargarEmpleados();
});

filtroRol.addEventListener("change", function () {
  busquedaApellido.value = "";
  cargarEmpleados();
});

// ---------------------------------------------------------------
// POST y PUT: crear o actualizar (según el formulario tenga un id o no)
// ---------------------------------------------------------------
formulario.addEventListener("submit", function (evento) {
  evento.preventDefault();

  // El rol se envía como objeto: la API espera { "id": ... }.
  // Si no se eligió ninguno, va null (el empleado queda sin rol).
  const empleado = {
    legajo: Number(campoLegajo.value),
    nombre: campoNombre.value,
    apellido: campoApellido.value,
    cuil: campoCuil.value,
    rol: campoRol.value === "" ? null : { id: Number(campoRol.value) }
  };

  let url = URL_API;
  let metodo = "POST";

  if (campoId.value !== "") {
    url = URL_API + "/" + campoId.value;
    metodo = "PUT";
  }

  fetch(url, {
    method: metodo,
    headers: armarHeaders(true),
    body: JSON.stringify(empleado)
  })
    .then(leerRespuesta)
    .then(() => {
      mostrarMensaje("Empleado guardado.", false);
      limpiarFormulario();
      cargarEmpleados();
      cargarSelectsLicencias();
    })
    .catch(error => mostrarMensaje(error.message, true));
});

// ---------------------------------------------------------------
// DELETE: eliminar empleado
// La API responde 204 (sin cuerpo): no se llama a response.json().
// ---------------------------------------------------------------
function eliminarEmpleado(id) {
  const e = empleados.find(empleado => empleado.id === id);

  if (!confirm("¿Eliminar a " + e.nombreCompleto + " (legajo " + e.legajo + ")?")) {
    return;
  }

  fetch(URL_API + "/" + id, { method: "DELETE", headers: armarHeaders(false) })
    .then(leerRespuesta)
    .then(() => {
      mostrarMensaje("Empleado eliminado.", false);
      // Si se estaba editando a este empleado, se vacía el formulario
      if (campoId.value === String(id)) {
        limpiarFormulario();
      }
      cargarEmpleados();
      cargarSelectsLicencias();
    })
    .catch(error => mostrarMensaje(error.message, true));
}

// ---------------------------------------------------------------
// Editar: pasa los datos del empleado al formulario
// ---------------------------------------------------------------
function editarEmpleado(id) {
  const e = empleados.find(empleado => empleado.id === id);

  campoId.value = e.id;
  campoLegajo.value = e.legajo;
  campoNombre.value = e.nombre;
  campoApellido.value = e.apellido;
  campoCuil.value = e.cuil;
  campoRol.value = e.rol ? e.rol.id : "";

  tituloFormulario.textContent = "Editando empleado " + e.legajo;
  botonCancelar.hidden = false;
  window.scrollTo({ top: 0, behavior: "smooth" });
}

function limpiarFormulario() {
  formulario.reset();
  campoId.value = "";
  tituloFormulario.textContent = "Nuevo empleado";
  botonCancelar.hidden = true;
}

botonCancelar.addEventListener("click", limpiarFormulario);

// ===============================================================
// LICENCIAS
// ===============================================================
const formularioLicencia = document.getElementById("formulario-licencia");
const licenciaEmpleado = document.getElementById("licencia-empleado");
const licenciaTipo = document.getElementById("licencia-tipo");
const licenciaDesde = document.getElementById("licencia-desde");
const licenciaHasta = document.getElementById("licencia-hasta");
const licenciaMotivo = document.getElementById("licencia-motivo");
const filtroLicencias = document.getElementById("filtro-licencias");
const tablaLicencias = document.getElementById("tabla-licencias");
const seccionLicencias = document.getElementById("seccion-licencias");

// La API manda las fechas como "2026-12-01"; en pantalla se muestran 01/12/2026
function formatearFecha(fecha) {
  const [anio, mes, dia] = fecha.split("-");
  return dia + "/" + mes + "/" + anio;
}

// ---------------------------------------------------------------
// Selects de empleados del formulario y del filtro.
// Se pide la lista completa aparte: el listado de arriba puede
// estar filtrado por apellido o rol y no traer a todos.
// ---------------------------------------------------------------
function cargarSelectsLicencias() {
  fetch(URL_API)
    .then(leerRespuesta)
    .then(response => response.json())
    .then(todos => {
      // Se guarda lo elegido para no perderlo al recargar las opciones
      const elegidoFormulario = licenciaEmpleado.value;
      const elegidoFiltro = filtroLicencias.value;

      let opcionesFormulario = `<option value="">Elegir...</option>`;
      let opcionesFiltro = `<option value="">Todos</option>`;

      todos.forEach(e => {
        const opcion = `<option value="${e.id}">${e.nombreCompleto} (legajo ${e.legajo})</option>`;
        opcionesFormulario += opcion;
        opcionesFiltro += opcion;
      });

      licenciaEmpleado.innerHTML = opcionesFormulario;
      filtroLicencias.innerHTML = opcionesFiltro;

      // Si el empleado elegido ya no existe, el select queda en la primera opción
      licenciaEmpleado.value = elegidoFormulario;
      filtroLicencias.value = elegidoFiltro;
      if (licenciaEmpleado.value !== elegidoFormulario) licenciaEmpleado.value = "";
      if (filtroLicencias.value !== elegidoFiltro) filtroLicencias.value = "";

      // Las licencias piden login: sin sesión no se consultan
      if (sesion) {
        cargarLicencias();
      }
    })
    .catch(error => mostrarMensaje(error.message, true));
}

// ---------------------------------------------------------------
// GET licencias: todas, o las de un empleado
// (GET /licencias o GET /empleados/{id}/licencias)
// ---------------------------------------------------------------
function cargarLicencias() {
  let url = URL_LICENCIAS;

  if (filtroLicencias.value !== "") {
    url = URL_API + "/" + filtroLicencias.value + "/licencias";
  }

  fetch(url, { headers: armarHeaders(false) })
    .then(leerRespuesta)
    .then(response => response.json())
    .then(mostrarLicencias)
    .catch(error => mostrarMensaje(error.message, true));
}

function mostrarLicencias(licencias) {
  if (licencias.length === 0) {
    tablaLicencias.innerHTML = `<tr><td colspan="6">No hay licencias para mostrar.</td></tr>`;
    return;
  }

  let html = "";

  licencias.forEach(l => {
    html += `
      <tr>
        <td>${l.empleado}</td>
        <td><span class="etiqueta ${l.tipo.toLowerCase()}">${l.tipo}</span></td>
        <td>${formatearFecha(l.fechaDesde)}</td>
        <td>${formatearFecha(l.fechaHasta)}</td>
        <td>${l.dias}</td>
        <td>${l.motivo ? l.motivo : "-"}</td>
      </tr>
    `;
  });

  tablaLicencias.innerHTML = html;
}

filtroLicencias.addEventListener("change", cargarLicencias);

// Botón "Licencias" de cada tarjeta: filtra la tabla por ese empleado,
// lo deja elegido en el formulario y baja hasta la sección
function verLicencias(id) {
  filtroLicencias.value = id;
  licenciaEmpleado.value = id;
  cargarLicencias();
  seccionLicencias.scrollIntoView({ behavior: "smooth" });
}

// ---------------------------------------------------------------
// POST licencia
// Los campos vacíos se mandan como null: así la API responde
// su 400 con un mensaje claro ("Hay que indicar ...").
// ---------------------------------------------------------------
formularioLicencia.addEventListener("submit", function (evento) {
  evento.preventDefault();

  const licencia = {
    empleadoId: licenciaEmpleado.value === "" ? null : Number(licenciaEmpleado.value),
    tipo: licenciaTipo.value === "" ? null : licenciaTipo.value,
    fechaDesde: licenciaDesde.value === "" ? null : licenciaDesde.value,
    fechaHasta: licenciaHasta.value === "" ? null : licenciaHasta.value,
    motivo: licenciaMotivo.value.trim() === "" ? null : licenciaMotivo.value.trim()
  };

  fetch(URL_LICENCIAS, {
    method: "POST",
    headers: armarHeaders(true),
    body: JSON.stringify(licencia)
  })
    .then(leerRespuesta)
    .then(response => response.json())
    .then(creada => {
      mostrarMensaje("Licencia guardada (" + creada.dias + " días).", false);
      // Se deja elegido el empleado para cargarle otra si hace falta
      licenciaTipo.value = "";
      licenciaDesde.value = "";
      licenciaHasta.value = "";
      licenciaMotivo.value = "";
      cargarLicencias();
    })
    .catch(error => mostrarMensaje(error.message, true));
});

// ===============================================================
// LOGIN / REGISTRO / CERRAR SESIÓN
// ===============================================================
const formLogin = document.getElementById("form-login");
const loginEmail = document.getElementById("login-email");
const loginPassword = document.getElementById("login-password");
const botonRegistrarse = document.getElementById("btn-registrarse");
const botonLogout = document.getElementById("btn-logout");
const usuarioActual = document.getElementById("usuario-actual");

// Pone o saca las clases "logueado" y "admin" en <body>.
// El CSS usa esas clases para mostrar u ocultar (.solo-admin, .solo-logueado, ...).
// Ocultar botones es comodidad: la seguridad real la hace la API (401 / 403).
function actualizarVistaSesion() {
  const logueado = sesion !== null;
  const esAdmin = logueado && sesion.rol === "ADMIN";

  document.body.classList.toggle("logueado", logueado);
  document.body.classList.toggle("admin", esAdmin);
  usuarioActual.textContent = logueado ? sesion.email + " (" + sesion.rol + ")" : "";

  if (!esAdmin) {
    limpiarFormulario();
  }
  if (logueado) {
    cargarLicencias();
  } else {
    tablaLicencias.innerHTML = "";
  }
}

function guardarSesion(datos) {
  sesion = datos;
  try {
    localStorage.setItem("sesion", JSON.stringify(datos));
  } catch (e) {
    // Si el navegador no deja guardar, la sesión dura hasta recargar la página
  }
  actualizarVistaSesion();
}

function cerrarSesion() {
  sesion = null;
  try {
    localStorage.removeItem("sesion");
  } catch (e) {
    // nada que hacer
  }
  actualizarVistaSesion();
}

// POST /auth/login → { token, email, rol }
function iniciarSesion(email, password) {
  fetch(URL_AUTH + "/login", {
    method: "POST",
    headers: { "Content-Type": "application/json" },
    body: JSON.stringify({ email: email, password: password })
  })
    .then(leerRespuesta)
    .then(response => response.json())
    .then(datos => {
      guardarSesion(datos);
      formLogin.reset();
      mostrarMensaje("Sesión iniciada como " + datos.email + ".", false);
    })
    .catch(error => mostrarMensaje(error.message, true));
}

formLogin.addEventListener("submit", function (evento) {
  evento.preventDefault();
  iniciarSesion(loginEmail.value, loginPassword.value);
});

// POST /auth/register y, si sale bien, login automático con los mismos datos
botonRegistrarse.addEventListener("click", function () {
  const email = loginEmail.value;
  const password = loginPassword.value;

  fetch(URL_AUTH + "/register", {
    method: "POST",
    headers: { "Content-Type": "application/json" },
    body: JSON.stringify({ email: email, password: password })
  })
    .then(leerRespuesta)
    .then(() => iniciarSesion(email, password))
    .catch(error => mostrarMensaje(error.message, true));
});

botonLogout.addEventListener("click", function () {
  cerrarSesion();
  mostrarMensaje("Sesión cerrada.", false);
});

// Carga inicial
actualizarVistaSesion();
cargarRoles();
cargarEmpleados();
cargarSelectsLicencias();
