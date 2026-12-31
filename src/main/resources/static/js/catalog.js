(() => {
  const grid = document.getElementById('foodGrid');
  if (!grid) return;
  const $ = id => document.getElementById(id);
  const cards = [...grid.querySelectorAll('.market-food')];
  const chips = [...document.querySelectorAll('#categoryTiles [data-filter]')];
  const search = $('foodSearch'), sort = $('foodSort'), available = $('inStock'), savedOnly = $('savedOnly'), offers = $('offersOnly');
  const dialog = $('foodDetails');
  const descriptions = {
    'chicken biryani':'Aromatic spiced rice served with tender chicken, a satisfying classic lunch.',
    'beef tehari':'Fragrant rice and savoury beef in the traditional tehari style.',
    'chicken fried rice':'Wok-style rice with chicken and colourful vegetables.',
    'rice & chicken curry':'Steamed rice paired with a rich, savoury chicken curry.',
    'egg khichuri':'Comforting rice and lentils served with egg.',
    'grilled chicken rice':'Grilled chicken served with rice for a substantial meal.',
    'chicken burger':'A juicy chicken filling with fresh vegetables inside a soft burger bun.',
    'beef burger':'A savoury beef patty in a bun, with crisp vegetables and sauce.',
    'chicken shawarma':'A warm wrap filled with seasoned chicken and vegetables.',
    'chicken pizza':'Pizza topped with chicken, cheese and a savoury sauce.',
    'crispy fried chicken':'Golden, crunchy chicken pieces with a savoury seasoning.',
    'french fries':'Crisp golden potato fries, perfect as a side or snack.',
    'singara':'A flaky savoury pastry with a traditional spiced filling.',
    'chicken spring roll':'Crispy rolls with a savoury chicken and vegetable filling.',
    'potato wedges':'Thick-cut potato wedges with a golden, seasoned exterior.',
    'chicken sandwich':'A classic sandwich with chicken filling and vegetables.',
    'vegetable noodles':'Tossed noodles with colourful vegetables and savoury seasoning.',
    'chicken pasta':'A comforting pasta dish with chicken and a rich sauce.',
    'mango juice':'A bright, fruity mango drink for a refreshing break.',
    'orange juice':'A citrus-flavoured drink with a refreshing orange taste.',
    'iced lemon tea':'Chilled tea with a refreshing hint of lemon.',
    'milk tea':'A warm, comforting cup of classic milk tea.',
    'chocolate cake':'A rich chocolate cake slice for a sweet finish.',
    'caramel pudding':'Smooth custard-style pudding finished with caramel.',
    'paratha & egg':'Golden layered flatbread paired with egg, ideal for breakfast.',
    'omelette & toast':'A classic omelette with toast for a simple breakfast.',
    'chicken soup':'A warming bowl of chicken soup, ideal for a lighter meal.',
    'garden salad':'A crisp mix of colourful garden vegetables.',
    'vanilla ice cream':'A smooth, creamy vanilla-flavoured frozen dessert.',
    'chocolate brownie':'A rich chocolate brownie with a soft, indulgent centre.',
    'cold coffee':'A chilled coffee drink with a creamy finish.',
    'strawberry milkshake':'A creamy strawberry-flavoured cold drink.'
  };
  const categoryPhoto = {'lunch':'chicken-biryani','fast food':'chicken-burger','drinks':'mango-juice','rice & meals':'chicken-biryani','burgers & wraps':'chicken-burger','pizza & sides':'chicken-pizza','snacks':'singara','light meals':'garden-salad','beverages':'mango-juice','desserts':'chocolate-cake','breakfast':'paratha-egg'};
  const key = s => String(s || '').trim().toLocaleLowerCase();
  const description = card => descriptions[key(card.dataset.name)] || 'Explore this item from our ' + card.dataset.category + ' menu. Ask the canteen for preparation and ingredient details.';
  const money = n => '৳' + Number(n).toLocaleString('en-BD',{minimumFractionDigits:2,maximumFractionDigits:2});
  let favorites = new Set();
  try { const raw = JSON.parse(localStorage.getItem('canteen.saved.v1') || '[]'); if(Array.isArray(raw)) favorites = new Set(raw.map(String)); } catch (_) {}
  let category = 'all', onlyFavorites = false, activeCard = null, dialogTrigger = null;
  const save = () => { try { localStorage.setItem('canteen.saved.v1',JSON.stringify([...favorites])); } catch (_) {} };
  function syncFavorites() {
    cards.forEach(card => {
      const button = card.querySelector('[data-favorite]'), saved = favorites.has(card.dataset.id);
      button.textContent = saved ? '♥' : '♡';
      button.setAttribute('aria-pressed',String(saved));
      button.setAttribute('aria-label',(saved?'Remove from saved: ':'Save ') + card.dataset.name);
    });
    $('savedCount').textContent = cards.filter(c => favorites.has(c.dataset.id)).length;
    savedOnly.setAttribute('aria-pressed',String(onlyFavorites));
  }
  cards.forEach(card => {
    card.querySelector('[data-description]').textContent = description(card);
    card.querySelectorAll('[data-details]').forEach(button=>button.addEventListener('click',()=>showDetails(card,button)));
    card.querySelector('[data-favorite]').addEventListener('click',()=>{
      const id=card.dataset.id; favorites.has(id)?favorites.delete(id):favorites.add(id); save(); syncFavorites(); update();
    });
  });
  chips.forEach(chip => {
    const filter=chip.dataset.filter, card=cards.find(c=>c.dataset.category===filter), image=chip.querySelector('img');
    const slug=categoryPhoto[key(filter)];
    if (filter !== 'all' && image) { if(slug) image.src='/images/menu/'+slug+'.jpg'; else if(card) {image.src=card.querySelector('.market-photo img').src; image.dataset.foodName=card.dataset.name;} }
    chip.addEventListener('click',()=>{ category=filter; update(); $('menu').scrollIntoView({behavior:'smooth',block:'start'}); });
  });
  const query = new URLSearchParams(location.search);
  if(query.get('category')) { const found=chips.find(c=>key(c.dataset.filter)===key(query.get('category'))); if(found) category=found.dataset.filter; }
  document.querySelectorAll('[data-promo]').forEach(a=>a.addEventListener('click',()=>{ const found=chips.find(c=>key(c.dataset.filter)===key(a.dataset.promo)); category=found?found.dataset.filter:'all'; update(); }));
  document.querySelectorAll('[data-promo-food],[data-offers-only]').forEach(a=>a.addEventListener('click',()=>{category='all';search.value=a.dataset.promoFood||'';available.checked=false;onlyFavorites=false;if(offers)offers.checked=a.hasAttribute('data-offers-only');syncFavorites();update();}));
  if($('offers')&&!document.querySelector('.offer-card')) $('offers').hidden=true;
  function update() {
    const q=key(search.value);
    const compare={low:(a,b)=>Number(a.dataset.price)-Number(b.dataset.price),high:(a,b)=>Number(b.dataset.price)-Number(a.dataset.price),rating:(a,b)=>Number(b.dataset.rating)-Number(a.dataset.rating),name:(a,b)=>a.dataset.name.localeCompare(b.dataset.name)};
    const ordered=[...cards]; if(compare[sort.value]) ordered.sort(compare[sort.value]);
    let total=0;
    ordered.forEach(card=>{
      const d=card.dataset;
      card.hidden= !((category==='all'||d.category===category) && key(d.name+' '+d.category+' '+description(card)).includes(q) && (!available.checked||Number(d.stock)>0) && (!onlyFavorites||favorites.has(d.id)) && (!offers?.checked||Number(d.discount)>0));
      if(!card.hidden) total++;
      grid.append(card);
    });
    $('resultCount').textContent=total+(total===1?' item':' items')+' found';
    $('catalogEmpty').hidden=total!==0;
    chips.forEach(c=>{const on=c.dataset.filter===category;c.classList.toggle('selected',on);c.setAttribute('aria-pressed',String(on));});
  }
  search.addEventListener('input',update);sort.addEventListener('change',update);available.addEventListener('change',update);offers?.addEventListener('change',update);
  savedOnly.addEventListener('click',()=>{onlyFavorites=!onlyFavorites;syncFavorites();update();});
  $('clearFilters').addEventListener('click',()=>{category='all';search.value='';sort.value='default';available.checked=false;if(offers) offers.checked=false;onlyFavorites=false;syncFavorites();update();});
  function updateQty(){
    if(!activeCard||!$('detailQuantity')) return;
    const qty=$('detailQuantity'), max=Math.max(1,Number(activeCard.dataset.stock));
    const n=Math.min(max,Math.max(1,Math.trunc(Number(qty.value)||1)));qty.value=n;
    $('detailTotal').textContent=money(n*Number(activeCard.dataset.price));
    dialog.querySelector('[data-qty="-1"]').disabled=n<=1;
    dialog.querySelector('[data-qty="1"]').disabled=n>=max;
  }
  function showDetails(card,trigger){
    activeCard=card;dialogTrigger=trigger;
    const d=card.dataset, image=card.querySelector('.market-photo img');
    $('detailTitle').textContent=d.name;$('detailCategory').textContent=d.category;
    delete $('detailImage').dataset.fallbackStage; $('detailImage').classList.remove('placeholder-photo'); $('detailImage').src=image.currentSrc||image.src;$('detailImage').alt=d.name;$('detailImage').dataset.foodName=d.name;
    $('detailDescription').textContent=description(card);$('detailRating').textContent='★ '+d.rating+' / 5';
    $('detailStock').textContent=Number(d.stock)>0?d.stock+' available':'Sold out';$('detailStock').classList.toggle('unavailable',Number(d.stock)<=0);
    $('detailPrice').textContent=money(d.price);if($('detailSavings')){ $('detailSavings').hidden=!(Number(d.discount)>0);$('detailSavings').textContent=Number(d.discount)>0?'Save '+money(Number(d.originalPrice)-Number(d.price))+' • '+d.discount+'% off':''; } if($('detailReview')) $('detailReview').href=$('detailReview').dataset.loggedIn==='true'?'/reviews/add/'+encodeURIComponent(d.id):'/login';$('detailUnavailable').hidden=Number(d.stock)>0;
    if($('detailForm')){$('detailForm').hidden=Number(d.stock)<=0;$('detailId').value=d.id;$('detailQuantity').value=1;$('detailQuantity').max=Math.max(1,Number(d.stock));updateQty();}
    if($('detailLogin')) $('detailLogin').hidden=Number(d.stock)<=0;
    if(!dialog.open) dialog.showModal();
    $('closeDetails').focus();
  }
  $('closeDetails').addEventListener('click',()=>dialog.close());
  dialog.addEventListener('click',e=>{if(e.target===dialog)dialog.close();});
  dialog.addEventListener('close',()=>{dialogTrigger?.focus();activeCard=null;});
  if($('detailQuantity')){
    $('detailQuantity').addEventListener('change',updateQty);
    $('detailQuantity').addEventListener('input',()=>{const n=Number($('detailQuantity').value);if(n>=1&&n<=Number(activeCard?.dataset.stock))$('detailTotal').textContent=money(n*Number(activeCard.dataset.price));});
    dialog.querySelectorAll('[data-qty]').forEach(button=>button.addEventListener('click',()=>{$('detailQuantity').value=Number($('detailQuantity').value)+Number(button.dataset.qty);updateQty();}));
    $('detailForm').addEventListener('submit',updateQty);
  }
  syncFavorites();update();
})();
