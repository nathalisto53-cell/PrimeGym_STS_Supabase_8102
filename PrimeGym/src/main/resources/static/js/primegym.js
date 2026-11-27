(() => {
  const pathname = window.location.pathname;
  for (const a of document.querySelectorAll('.nav-item')) {
    const href = a.getAttribute('href') || '';
    if (href !== '/dashboard' && pathname.startsWith(href)) a.classList.add('active');
    else if (pathname === '/dashboard' && href === '/dashboard') a.classList.add('active');
  }

  for (const f of document.querySelectorAll('form[data-confirm]')) {
    f.addEventListener('submit', e => {
      if (!confirm(f.dataset.confirm)) e.preventDefault();
    });
  }

  // Selector de biblioteca de ejercicios en rutinas/ejercicios.html
  const catSelect = document.getElementById('catalogoId');
  if (catSelect) {
    const nombre = document.getElementById('nombreEjercicio');
    const grupo = document.getElementById('grupoMuscular');
    const imagen = document.getElementById('imagenUrl');
    const video = document.getElementById('videoUrl');
    const instrucciones = document.getElementById('instrucciones');
    const descanso = document.getElementById('descansoSegundos');
    const previewWrap = document.getElementById('catalogoPreview');
    const previewImg = document.getElementById('catalogoPreviewImg');
    const previewMeta = document.getElementById('catalogoPreviewMeta');

    const aplicarCatalogo = () => {
      const opt = catSelect.options[catSelect.selectedIndex];
      if (!opt || !opt.value) {
        if (previewWrap) previewWrap.hidden = true;
        return;
      }
      if (nombre) nombre.value = opt.dataset.nombre || '';
      if (grupo) grupo.value = opt.dataset.grupo || '';
      if (imagen) imagen.value = opt.dataset.imagen || '';
      if (video) video.value = opt.dataset.video || '';
      if (instrucciones) instrucciones.value = opt.dataset.instrucciones || '';
      if (descanso && opt.dataset.descanso) descanso.value = opt.dataset.descanso;
      if (previewWrap && previewImg && opt.dataset.imagen) {
        previewImg.src = opt.dataset.imagen;
        previewImg.alt = opt.dataset.nombre || 'Vista previa del ejercicio';
        if (previewMeta) previewMeta.textContent = (opt.dataset.grupo || '') + ' · Descanso sugerido: ' + (opt.dataset.descanso || '60') + 's';
        previewWrap.hidden = false;
      }
    };
    catSelect.addEventListener('change', aplicarCatalogo);
  }

  // Modal Bootstrap 5 + reproductor HTML5 para videos demostrativos
  const modalEl = document.getElementById('videoEjercicioModal');
  const player = document.getElementById('videoEjercicioPlayer');
  const titulo = document.getElementById('videoEjercicioTitulo');
  const grupoBadge = document.getElementById('videoEjercicioGrupo');

  if (modalEl && player && typeof bootstrap !== 'undefined') {
    const modal = new bootstrap.Modal(modalEl);
    for (const btn of document.querySelectorAll('.btn-ver-video')) {
      btn.addEventListener('click', () => {
        const src = btn.dataset.videoUrl;
        if (!src) return;
        if (titulo) titulo.textContent = btn.dataset.videoTitulo || 'Demostración';
        if (grupoBadge) grupoBadge.textContent = btn.dataset.videoGrupo || 'TÉCNICA';
        player.src = src;
        player.load();
        modal.show();
      });
    }
    modalEl.addEventListener('hidden.bs.modal', () => {
      player.pause();
      player.removeAttribute('src');
      player.load();
    });
  }
})();
