/**
 * Motor de Privacidad Digital (Ley N° 7593/25) y Extracción E-Discovery Local
 * Procesa datos sensibles en memoria del navegador antes de compartir consultas en la nube.
 */

export function anonymizeLegalText(rawText) {
  const source = String(rawText || "");
  if (!source.trim()) {
    return { anonymized: "", map: {}, count: 0 };
  }

  const map = {};
  let ciCount = 0;
  let rucCount = 0;
  let telCount = 0;
  let mailCount = 0;
  let personCount = 0;

  const register = (prefix, index, original) => {
    const token = `[${prefix}_${index}]`;
    map[token] = original;
    return token;
  };

  let result = source;

  // Correos electrónicos
  result = result.replace(/\b[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\.[A-Za-z]{2,}\b/g, (match) => {
    mailCount += 1;
    return register("EMAIL", mailCount, match);
  });

  // RUC Paraguayo (ej. 80012345-6 o RUC 1234567-8)
  result = result.replace(/\b(?:RUC\s*(?:N°|Nro\.?|#)?\s*)?(\d{6,9}-\d)\b/gi, (match) => {
    rucCount += 1;
    return register("RUC", rucCount, match);
  });

  // Cédula de Identidad Paraguaya (C.I. N° 1.234.567 o CI 3456789)
  result = result.replace(/\b(?:C\.?\s*I\.?(?:\s*(?:N°|Nro\.?|Pol\.?))?\s*[:#]?\s*)(\d{1,3}(?:\.\d{3}){1,2}|\d{6,8})\b/gi, (match) => {
    ciCount += 1;
    return register("CI", ciCount, match);
  });

  // Teléfonos celulares/líneas de Paraguay (+595 o 09xx)
  result = result.replace(/(?:\+595\s*|0)(?:9[6-9]\d|21)[\s-]?\d{3}[\s-]?\d{3,4}\b/g, (match) => {
    telCount += 1;
    return register("TEL", telCount, match);
  });

  // Nombres precedidos de tratamientos o roles procesales comunes
  result = result.replace(
    /\b((?:Sr\.|Sra\.|Dr\.|Dra\.|Abog\.|Actor:|Demandado:|Cliente:)\s+)([A-ZÁÉÍÓÚÑ][a-záéíóúñ]+(?:\s+[A-ZÁÉÍÓÚÑ][a-záéíóúñ]+){1,3})/g,
    (_, prefix, fullName) => {
      personCount += 1;
      const token = register("PERSONA", personCount, fullName);
      return `${prefix}${token}`;
    }
  );

  return {
    anonymized: result,
    map,
    count: Object.keys(map).length
  };
}

export function reidentifyLegalText(anonymizedText, tokenMap) {
  let text = String(anonymizedText || "");
  if (!tokenMap || typeof tokenMap !== "object") return text;
  for (const [token, original] of Object.entries(tokenMap)) {
    text = text.split(token).join(original);
  }
  return text;
}

export function analyzeEDiscoveryText(rawText) {
  const source = String(rawText || "");
  const dates = Array.from(new Set(source.match(/\b\d{1,2}[/-]\d{1,2}[/-]\d{2,4}\b/g) || []));
  const amounts = Array.from(
    new Set(source.match(/\b(?:Gs\.?|PYG|₲)\s*\d{1,3}(?:[.,]\d{3})+(?:[.,]\d+)?/gi) || [])
  );
  const laws = Array.from(
    new Set(source.match(/\b(?:Ley\s*(?:N°|Nro\.?)?\s*\d{2,5}\/\d{2,4}|Art\.?\s*\d+(?:\s*(?:inc\.|y\s*ss\.))?(?:\s*(?:C\.P\.C\.|C\.T\.|C\.P\.|C\.N\.))?)/gi) || [])
  );
  const ids = Array.from(
    new Set(source.match(/\b\d{6,9}-\d\b|\b(?:C\.?\s*I\.?\s*(?:N°)?\s*)\d{1,3}(?:\.\d{3}){1,2}\b/gi) || [])
  );

  return {
    dates,
    amounts,
    laws,
    ids,
    wordCount: source.trim() ? source.trim().split(/\s+/).length : 0
  };
}
