-- OPCIONAL - solo para pruebas locales. Ejecutar DESPUES de 01_esquema.sql, en Supabase > SQL Editor.
-- Crea 4 usuarios (uno por rol), un entrenador, un socio, un plan y una membresia vigente.
-- ANTES de ejecutar, cambia v_clave por una clave tuya (minimo 8 caracteres).
-- La clave se guarda como hash BCrypt (pgcrypto), nunca en texto plano.
do $$
declare
  v_clave text := 'CAMBIA_ESTA_CLAVE';
  v_hash text;
  v_socio bigint;
  v_entrenador bigint;
  v_plan bigint;
begin
  if v_clave = 'CAMBIA_ESTA_CLAVE' or length(v_clave) < 8 then
    raise exception 'Edita v_clave antes de ejecutar este script.';
  end if;
  v_hash := extensions.crypt(v_clave, extensions.gen_salt('bf', 10));

  insert into primegym.socios (tipo_documento, numero_documento, nombres, apellidos, correo)
  values ('CC', '1000000001', 'Socio', 'Demo', 'socio.demo@primegym.test')
  on conflict (numero_documento) do nothing;
  select id into v_socio from primegym.socios where numero_documento = '1000000001';

  select id into v_entrenador from primegym.entrenadores where correo = 'entrenador.demo@primegym.test';
  if v_entrenador is null then
    insert into primegym.entrenadores (nombres, apellidos, especialidad, correo)
    values ('Entrenador', 'Demo', 'Fuerza y acondicionamiento', 'entrenador.demo@primegym.test')
    returning id into v_entrenador;
  end if;

  insert into primegym.planes (nombre, descripcion, duracion_dias, precio)
  values ('Plan Mensual Oro', 'Acceso completo durante 30 dias', 30, 90000)
  on conflict (nombre) do nothing;
  select id into v_plan from primegym.planes where nombre = 'Plan Mensual Oro';

  if not exists (select 1 from primegym.membresias where socio_id = v_socio) then
    insert into primegym.membresias (socio_id, plan_id, fecha_inicio, fecha_fin, estado)
    values (v_socio, v_plan, current_date, current_date + 29, 'ACTIVA');
  end if;

  insert into primegym.usuarios (username, password_hash, rol, socio_id, entrenador_id) values
    ('demo.admin',      v_hash, 'ADMINISTRADOR', null, null),
    ('demo.recepcion',  v_hash, 'RECEPCIONISTA', null, null),
    ('demo.entrenador', v_hash, 'ENTRENADOR',    null, v_entrenador),
    ('demo.socio',      v_hash, 'SOCIO',         v_socio, null)
  on conflict (username) do nothing;
end $$;
