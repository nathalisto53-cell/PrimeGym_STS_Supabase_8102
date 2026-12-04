-- PrimeGym — Actualizacion incremental no destructiva de URLs de videos ilustrativos
-- Ejecutar en Supabase > SQL Editor DESPUES de 03_mejoras_multimedia_catalogo.sql.
-- Solo rellena video_url cuando esta NULL o vacio; nunca sobrescribe rutas personalizadas existentes.
-- Nota: son animaciones ilustrativas de muestra (no demostraciones tecnicas certificadas).

update primegym.ejercicios_catalogo set video_url = '/video/sentadilla.mp4'
 where nombre = 'Sentadilla' and (video_url is null or trim(video_url) = '');
update primegym.ejercicios_catalogo set video_url = '/video/press_mancuernas.mp4'
 where nombre in ('Press de banca con mancuernas', 'Press con mancuernas') and (video_url is null or trim(video_url) = '');
update primegym.ejercicios_catalogo set video_url = '/video/peso_muerto.mp4'
 where nombre = 'Peso muerto' and (video_url is null or trim(video_url) = '');
update primegym.ejercicios_catalogo set video_url = '/video/remo_sentado.mp4'
 where nombre = 'Remo sentado' and (video_url is null or trim(video_url) = '');
update primegym.ejercicios_catalogo set video_url = '/video/jalon_pecho.mp4'
 where nombre = 'Jalón al pecho' and (video_url is null or trim(video_url) = '');
update primegym.ejercicios_catalogo set video_url = '/video/plancha.mp4'
 where nombre = 'Plancha abdominal' and (video_url is null or trim(video_url) = '');
update primegym.ejercicios_catalogo set video_url = '/video/curl_biceps.mp4'
 where nombre = 'Curl de bíceps' and (video_url is null or trim(video_url) = '');
update primegym.ejercicios_catalogo set video_url = '/video/caminadora.mp4'
 where nombre = 'Caminadora' and (video_url is null or trim(video_url) = '');

update primegym.ejercicios_rutina set video_url = '/video/sentadilla.mp4'
 where nombre_ejercicio = 'Sentadilla' and (video_url is null or trim(video_url) = '');
update primegym.ejercicios_rutina set video_url = '/video/press_mancuernas.mp4'
 where nombre_ejercicio in ('Press de banca con mancuernas', 'Press con mancuernas') and (video_url is null or trim(video_url) = '');
update primegym.ejercicios_rutina set video_url = '/video/peso_muerto.mp4'
 where nombre_ejercicio = 'Peso muerto' and (video_url is null or trim(video_url) = '');
update primegym.ejercicios_rutina set video_url = '/video/remo_sentado.mp4'
 where nombre_ejercicio = 'Remo sentado' and (video_url is null or trim(video_url) = '');
update primegym.ejercicios_rutina set video_url = '/video/jalon_pecho.mp4'
 where nombre_ejercicio = 'Jalón al pecho' and (video_url is null or trim(video_url) = '');
update primegym.ejercicios_rutina set video_url = '/video/plancha.mp4'
 where nombre_ejercicio = 'Plancha abdominal' and (video_url is null or trim(video_url) = '');
update primegym.ejercicios_rutina set video_url = '/video/curl_biceps.mp4'
 where nombre_ejercicio = 'Curl de bíceps' and (video_url is null or trim(video_url) = '');
update primegym.ejercicios_rutina set video_url = '/video/caminadora.mp4'
 where nombre_ejercicio = 'Caminadora' and (video_url is null or trim(video_url) = '');
