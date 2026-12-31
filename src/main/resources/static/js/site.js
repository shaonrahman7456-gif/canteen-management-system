(() => {
  const known = new Set(['chicken-biryani','beef-tehari','chicken-fried-rice','rice-chicken-curry','egg-khichuri','grilled-chicken-rice','chicken-burger','beef-burger','chicken-shawarma','chicken-pizza','crispy-fried-chicken','french-fries','singara','chicken-spring-roll','potato-wedges','chicken-sandwich','vegetable-noodles','chicken-pasta','mango-juice','orange-juice','iced-lemon-tea','milk-tea','chocolate-cake','caramel-pudding','paratha-egg','omelette-toast','chicken-soup','garden-salad','vanilla-ice-cream','chocolate-brownie','cold-coffee','strawberry-milkshake']);
  const slug = s => String(s||'').toLowerCase().replace(/[^a-z0-9]+/g,'-').replace(/^-|-$/g,'');
  function fallback(img) {
    if (!(img instanceof HTMLImageElement) || img.dataset.fallbackStage==='2') return;
    if(img.classList.contains('payment-brand')){img.hidden=true;return;}
    const name=img.dataset.foodName||img.closest('[data-name]')?.dataset.name||img.alt;
    const id=slug(name);
    if (known.has(id)&&img.dataset.fallbackStage!=='1'&&!img.src.endsWith('/'+id+'.jpg')) {
      img.dataset.fallbackStage='1';img.src='/images/menu/'+id+'.jpg'; img.title='Illustrative menu photo';
    } else {
      img.dataset.fallbackStage='2';img.src='/images/canteen-hero.jpg';img.alt='Food photo unavailable — illustrative canteen image';img.title='Food photo unavailable';img.classList.add('placeholder-photo');
    }
  }
  document.addEventListener('error',e=>fallback(e.target),true);
  document.querySelectorAll('img').forEach(img=>{if(img.complete&&img.naturalWidth===0&&!img.hidden&&img.getAttribute('src'))fallback(img);});
  const selected=document.getElementById('foodId'), preview=document.getElementById('selectedFoodPreview');
  if(selected&&preview) {
    function sync(){
      const o=selected.selectedOptions[0]; if(!o||!o.value)return;
      delete preview.dataset.fallbackStage;preview.classList.remove('placeholder-photo');
      preview.dataset.foodName=o.dataset.name;preview.alt=o.dataset.name;preview.src='/display-image?id='+encodeURIComponent(o.value);
      ['name','price','category','rating','originalPrice'].forEach(k=>{const field=document.getElementById(k);if(field)field.value=o.dataset[k]??'';});
    }
    selected.addEventListener('change',sync);sync();
  }
  const input=document.getElementById('photo'), upload=document.getElementById('uploadPreview');let objectUrl;
  if(input&&upload)input.addEventListener('change',()=>{if(objectUrl)URL.revokeObjectURL(objectUrl);const f=input.files[0];upload.hidden=!f;if(f&&f.type.startsWith('image/')){objectUrl=URL.createObjectURL(f);upload.src=objectUrl;}else upload.hidden=true;});
  document.querySelectorAll('input[type="password"]').forEach(input=>{
    const holder=document.createElement('div');holder.className='password-control';input.before(holder);holder.append(input);
    const b=document.createElement('button');b.type='button';b.className='password-toggle';b.textContent='Show';b.setAttribute('aria-label','Show password');holder.append(b);
    b.addEventListener('click',()=>{const visible=input.type==='password';input.type=visible?'text':'password';b.textContent=visible?'Hide':'Show';b.setAttribute('aria-label',visible?'Hide password':'Show password');});
  });
  document.querySelectorAll('form[action="/delete-food"],form[action="/admin/delete-order"]').forEach(form=>form.addEventListener('submit',e=>{if(!window.confirm('Are you sure you want to delete this item?'))e.preventDefault();}));
  const inventory=document.getElementById('inventorySearch');
  if(inventory) inventory.addEventListener('input',()=>{const q=inventory.value.trim().toLocaleLowerCase();document.querySelectorAll('[data-inventory-row]').forEach(row=>row.hidden=!row.textContent.toLocaleLowerCase().includes(q));});
})();
