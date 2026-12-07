/**
 * Mensaje de error o de confirmación con icono. Se anuncia a los lectores de pantalla.
 * @param {{tipo: 'error'|'ok', children: React.ReactNode}} props
 */
export default function Alerta({ tipo = 'error', children }) {
  if (!children) return null;
  const esError = tipo === 'error';
  return (
    <div className={'alert py-2 ' + (esError ? 'alert-mk' : 'alert-ok')} role={esError ? 'alert' : 'status'}>
      <i className={'bi me-1 ' + (esError ? 'bi-exclamation-triangle' : 'bi-check-circle')} aria-hidden="true"></i>
      {children}
    </div>
  );
}
