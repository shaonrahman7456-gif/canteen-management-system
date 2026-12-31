(() => {
  const grid = document.getElementById('foodGrid');
  const search = document.getElementById('foodSearch');
  const categoryTiles = document.getElementById('categoryTiles');
  if (!grid || !search || !categoryTiles) return;

  const cards = Array.from(grid.querySelectorAll('.market-food'));
  const chips = Array.from(categoryTiles.querySelectorAll('[data-filter]'));
  const count = document.getElementById('resultCount');
  const empty = document.getElementById('catalogEmpty');
  const reset = document.getElementById('clearFilters');
  let category = 'all';

  // Display an actual menu image for each category, not an unrelated stock icon.
  chips.forEach(chip => {
    const slot = chip.querySelector('.category-photo');
    const card = cards.find(c => c.dataset.category === chip.dataset.filter);
    const src = card?.querySelector('img')?.getAttribute('src');
    if (slot && src) {
      const image = document.createElement('img');
      image.src = src;
      image.alt = '';
      slot.append(image);
    }
  });

  function update() {
    const query = search.value.trim().toLocaleLowerCase();
    let total = 0;
    cards.forEach(card => {
      const matchesCategory = category === 'all' || card.dataset.category === category;
      const matchesQuery = (card.dataset.name + ' ' + card.dataset.category).toLocaleLowerCase().includes(query);
      card.hidden = !(matchesCategory && matchesQuery);
      if (!card.hidden) total++;
    });
    count.textContent = total + (total === 1 ? ' item' : ' items') + ' available to view';
    empty.hidden = total !== 0;
    chips.forEach(chip => {
      const selected = chip.dataset.filter === category;
      chip.classList.toggle('selected', selected);
      chip.setAttribute('aria-pressed', String(selected));
    });
  }
  chips.forEach(chip => chip.addEventListener('click', () => {
    category = chip.dataset.filter;
    update();
    document.getElementById('menu')?.scrollIntoView({behavior: 'smooth', block: 'start'});
  }));
  search.addEventListener('input', update);
  reset?.addEventListener('click', () => { category = 'all'; search.value = ''; update(); });
  update();
})();
