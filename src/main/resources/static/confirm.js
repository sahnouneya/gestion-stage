document.addEventListener('click', e => {
  const cible = e.target.closest('[data-confirm]');
  if (cible && !confirm(cible.dataset.confirm)) e.preventDefault();
});
