/**
 * Exportador de Informes Formales A4 / PDF de LEX IA Paraguay (www.lexiapy.com)
 * Renderiza el documento en el contenedor #print-sheet-root y ejecuta window.print()
 * sin depender de ventanas emergentes que puedan ser bloqueadas.
 */

export function escapeHtml(str) {
  return String(str ?? "")
    .replace(/&/g, "&amp;")
    .replace(/</g, "&lt;")
    .replace(/>/g, "&gt;")
    .replace(/"/g, "&quot;")
    .replace(/'/g, "&#39;");
}

export function printFormalReport({ title, subtitle, metadata = [], sections = [], preferences = {}, footerNote = "" }) {
  const root = document.getElementById("print-sheet-root");
  if (!root) {
    window.print();
    return;
  }

  const nowStr = new Date().toLocaleString("es-PY");
  const lawyer = escapeHtml(preferences.lawyerName || "Profesional LEX IA");
  const firm = escapeHtml(preferences.lawFirmName || "LEX IA Paraguay");
  const matricula = escapeHtml(preferences.matriculaCsj || "");

  const metaHtml = metadata
    .map(
      (item) => `
      <div class="print-meta-item">
        <span>${escapeHtml(item.label)}</span>
        <strong>${escapeHtml(item.value)}</strong>
      </div>`
    )
    .join("");

  const sectionsHtml = sections
    .map((sec) => {
      const rowsHtml = (sec.rows || [])
        .map(
          (r) => `
          <tr>
            <td>${escapeHtml(r.label)}</td>
            <td class="print-right"><strong>${escapeHtml(r.value)}</strong></td>
          </tr>`
        )
        .join("");
      const bodyHtml = sec.text
        ? `<div class="print-paragraph">${escapeHtml(sec.text).replace(/\n/g, "<br>")}</div>`
        : "";
      return `
        <section class="print-section">
          <h3>${escapeHtml(sec.heading)}</h3>
          ${rowsHtml ? `<table class="print-table"><tbody>${rowsHtml}</tbody></table>` : ""}
          ${bodyHtml}
        </section>`;
    })
    .join("");

  root.innerHTML = `
    <article class="print-document">
      <header class="print-header">
        <div>
          <div class="print-brand">LEX IA PARAGUAY · WWW.LEXIAPY.COM</div>
          <h1>${escapeHtml(title)}</h1>
          ${subtitle ? `<p class="print-sub">${escapeHtml(subtitle)}</p>` : ""}
        </div>
        <div class="print-firm">
          <strong>${firm}</strong>
          <div>${lawyer}</div>
          <div>${matricula}</div>
          <div>Emitido: ${escapeHtml(nowStr)}</div>
        </div>
      </header>
      ${metaHtml ? `<div class="print-meta-grid">${metaHtml}</div>` : ""}
      ${sectionsHtml}
      <footer class="print-footer">
        <p>${escapeHtml(
          footerNote ||
            "Informe generado por LEX IA Paraguay (www.lexiapy.com). Verificar toda cita y cómputo con fuentes oficiales (BACN, Poder Judicial y CSJ) antes de su presentación profesional."
        )}</p>
      </footer>
    </article>
  `;

  window.print();
}
