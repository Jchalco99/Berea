#!/usr/bin/env node
/**
 * Sube un archivo JSON de volumen a Cloud Firestore (colecciones `volumenes` y `paquetes`).
 * Sin dependencias externas: usa `fetch` nativo de Node.js y el token de `gcloud`.
 *
 * Uso:
 *   node scripts/subir_volumen.js scripts/volumenes/volumen_1.json
 */

const fs = require('fs');
const path = require('path');
const { execSync } = require('child_process');

const MAX_DOC_BYTES = 950_000;
const FORBIDDEN_FIELDS = ['respuestaIncorrecta1', 'respuestaIncorrecta2', 'respuestaIncorrecta3'];
const ALLOWED_CATEGORIES = [
  'apostol',
  'rey',
  'profeta',
  'sacerdote',
  'mujer_biblica',
  'personaje',
  'lugar',
  'numero',
  'objeto_simbolo',
  'libro_cita',
  'evento_accion',
  'frase_ensenanza'
];

function getProjectId() {
  const rcPath = path.resolve(__dirname, '..', '.firebaserc');
  if (fs.existsSync(rcPath)) {
    const rc = JSON.parse(fs.readFileSync(rcPath, 'utf8'));
    if (rc?.projects?.default) return rc.projects.default;
  }
  return 'reto-biblico-app';
}

function getAccessToken() {
  try {
    return execSync('gcloud auth print-access-token', { encoding: 'utf8' }).trim();
  } catch (err) {
    throw new Error('No se pudo obtener el token de gcloud. Ejecuta `gcloud auth login` primero.');
  }
}

function validateVolume(vol) {
  if (!Number.isInteger(vol.volumenId) || vol.volumenId <= 0) {
    throw new Error('`volumenId` debe ser un entero positivo.');
  }
  if (typeof vol.titulo !== 'string' || vol.titulo.trim().length === 0) {
    throw new Error('`titulo` debe ser un texto no vacío.');
  }
  if (typeof vol.descripcion !== 'string') {
    throw new Error('`descripcion` debe ser texto.');
  }
  if (!Number.isInteger(vol.version) || vol.version <= 0) {
    throw new Error('`version` debe ser un entero positivo.');
  }
  if (typeof vol.disponible !== 'boolean') {
    throw new Error('`disponible` debe ser booleano.');
  }
  if (!Array.isArray(vol.preguntas) || vol.preguntas.length === 0) {
    throw new Error('`preguntas` debe ser un arreglo no vacío.');
  }

  const seenIds = new Set();
  for (let i = 0; i < vol.preguntas.length; i++) {
    const p = vol.preguntas[i];
    for (const forbidden of FORBIDDEN_FIELDS) {
      if (forbidden in p) {
        throw new Error(`La pregunta #${i} contiene el campo prohibido '${forbidden}'.`);
      }
    }
    if (typeof p.remoteId !== 'string' || !p.remoteId.trim()) {
      throw new Error(`La pregunta #${i} no tiene un 'remoteId' válido.`);
    }
    if (seenIds.has(p.remoteId)) {
      throw new Error(`'remoteId' duplicado: '${p.remoteId}'.`);
    }
    seenIds.add(p.remoteId);

    if (!Number.isInteger(p.numeroTarjeta) || p.numeroTarjeta <= 0) {
      throw new Error(`La pregunta '${p.remoteId}' no tiene un 'numeroTarjeta' válido.`);
    }
    if (typeof p.textoPregunta !== 'string' || !p.textoPregunta.trim()) {
      throw new Error(`La pregunta '${p.remoteId}' no tiene 'textoPregunta'.`);
    }
    if (typeof p.respuestaCorrecta !== 'string' || !p.respuestaCorrecta.trim()) {
      throw new Error(`La pregunta '${p.remoteId}' no tiene 'respuestaCorrecta'.`);
    }
    if (!ALLOWED_CATEGORIES.includes(p.categoria)) {
      throw new Error(`La pregunta '${p.remoteId}' tiene una 'categoria' inválida: '${p.categoria}'.`);
    }
    if (typeof p.claveRespuesta !== 'string' || !p.claveRespuesta.trim()) {
      throw new Error(`La pregunta '${p.remoteId}' no tiene un 'claveRespuesta' válido.`);
    }
  }
}

function toFirestoreValue(val) {
  if (val === null || val === undefined) return { nullValue: null };
  if (typeof val === 'boolean') return { booleanValue: val };
  if (typeof val === 'number') {
    return Number.isInteger(val)
      ? { integerValue: String(val) }
      : { doubleValue: val };
  }
  if (typeof val === 'string') return { stringValue: val };
  if (Array.isArray(val)) {
    return { arrayValue: { values: val.map(toFirestoreValue) } };
  }
  if (typeof val === 'object') {
    const fields = {};
    for (const [k, v] of Object.entries(val)) {
      fields[k] = toFirestoreValue(v);
    }
    return { mapValue: { fields } };
  }
  throw new Error(`Tipo no soportado para Firestore: ${typeof val}`);
}

function toFirestoreFields(obj) {
  const fields = {};
  for (const [k, v] of Object.entries(obj)) {
    fields[k] = toFirestoreValue(v);
  }
  return { fields };
}

async function patchDocument(projectId, token, collection, docId, data) {
  const url = `https://firestore.googleapis.com/v1/projects/${projectId}/databases/(default)/documents/${collection}/${docId}`;
  const body = JSON.stringify(toFirestoreFields(data));
  const bytes = Buffer.byteLength(body, 'utf8');
  if (bytes > MAX_DOC_BYTES) {
    throw new Error(`El documento ${collection}/${docId} pesa ${bytes} bytes y supera el límite seguro de ${MAX_DOC_BYTES} bytes.`);
  }

  const res = await fetch(url, {
    method: 'PATCH',
    headers: {
      Authorization: `Bearer ${token}`,
      'Content-Type': 'application/json'
    },
    body
  });

  if (!res.ok) {
    const errText = await res.text();
    throw new Error(`Error al subir ${collection}/${docId} (HTTP ${res.status}): ${errText}`);
  }

  return bytes;
}

async function main() {
  const fileArg = process.argv[2];
  if (!fileArg) {
    console.error('Uso: node scripts/subir_volumen.js <ruta-al-json>');
    process.exit(1);
  }

  const filePath = path.resolve(process.cwd(), fileArg);
  if (!fs.existsSync(filePath)) {
    console.error(`No se encontró el archivo: ${filePath}`);
    process.exit(1);
  }

  const vol = JSON.parse(fs.readFileSync(filePath, 'utf8'));
  validateVolume(vol);

  const projectId = getProjectId();
  const token = getAccessToken();
  const docId = String(vol.volumenId);

  const metadata = {
    volumenId: vol.volumenId,
    titulo: vol.titulo,
    descripcion: vol.descripcion,
    version: vol.version,
    totalPreguntas: vol.preguntas.length,
    disponible: vol.disponible
  };

  const paquete = {
    volumenId: vol.volumenId,
    version: vol.version,
    preguntas: vol.preguntas.map((p) => ({
      remoteId: p.remoteId,
      volumen: vol.volumenId,
      numeroTarjeta: p.numeroTarjeta,
      textoPregunta: p.textoPregunta,
      respuestaCorrecta: p.respuestaCorrecta,
      categoria: p.categoria,
      claveRespuesta: p.claveRespuesta,
      referenciaBiblica: p.referenciaBiblica ?? null,
      explicacionAdicional: p.explicacionAdicional ?? null,
      nombreImagen: p.nombreImagen ?? null
    }))
  };

  const metaBytes = await patchDocument(projectId, token, 'volumenes', docId, metadata);
  const packBytes = await patchDocument(projectId, token, 'paquetes', docId, paquete);

  console.log(`Volumen ${docId} subido a '${projectId}' (default):`);
  console.log(`  - volumenes/${docId}: ${metaBytes} bytes (v${vol.version}, ${vol.preguntas.length} preguntas)`);
  console.log(`  - paquetes/${docId}:  ${packBytes} bytes`);
}

main().catch((err) => {
  console.error(err.message);
  process.exit(1);
});
