(() => {
  const form=document.getElementById('heroSearchForm');
  if(form) form.addEventListener('submit',event=>{
    event.preventDefault();
    const mainSearch=document.getElementById('foodSearch');
    const clear=document.getElementById('clearFilters');
    if(clear) clear.click();
    if(mainSearch){
      mainSearch.value=document.getElementById('heroSearchText').value;
      mainSearch.dispatchEvent(new Event('input',{bubbles:true}));
      document.getElementById('menu').scrollIntoView({behavior:window.matchMedia('(prefers-reduced-motion: reduce)').matches?'auto':'smooth'});
      mainSearch.focus({preventScroll:true});
    }
  });
  const payments=[...document.querySelectorAll('input[name="paymentOption"]')],ref=document.getElementById('referenceField');
  if(payments.length && ref){
    function syncPayment(){
      const cash=payments.find(p=>p.checked)?.value==='cash_on_delivery';
      ref.hidden=cash;
      if(cash){const input=document.getElementById('referenceNumber');if(input)input.value='';}
    }
    payments.forEach(p=>p.addEventListener('change',syncPayment));syncPayment();
  }
  const getStatus=s=>String(s||'').trim().toLowerCase();
  document.querySelectorAll('.tracking-strip').forEach(strip=>{
    const status=getStatus(strip.dataset.trackStatus);
    const current=({pending:0,confirmed:1,shipped:2,delivered:3})[status];
    if(current===undefined){strip.hidden=true;return;}
    strip.querySelectorAll('[data-stage]').forEach(node=>{
      const stage=Number(node.dataset.stage);
      node.classList.toggle('completed',stage<=current);
      node.classList.toggle('current',stage===current);
      node.querySelector('span').textContent=stage<=current?'✓':String(stage+1);
      if(stage===current)node.setAttribute('aria-current','step');
    });
  });
  const filters=document.getElementById('historyFilters');
  if(filters){
    const cards=[...document.querySelectorAll('[data-order-status]')];
    filters.querySelectorAll('button').forEach(button=>button.addEventListener('click',()=>{
      const filter=button.dataset.orderFilter;
      filters.querySelectorAll('button').forEach(b=>b.setAttribute('aria-pressed',String(b===button)));
      let count=0;
      cards.forEach(card=>{
        const s=getStatus(card.dataset.orderStatus);
        card.hidden=!(filter==='all'||(filter==='delivered'&&s==='delivered')||(filter==='active'&&['pending','confirmed','shipped'].includes(s)));
        if(!card.hidden)count++;
      });
      const empty=document.getElementById('historyEmpty');if(empty)empty.hidden=count!==0||cards.length===0;
    }));
  }
})();
