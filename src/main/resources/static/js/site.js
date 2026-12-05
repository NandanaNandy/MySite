const form = document.getElementById('contact-form');
const button = form.querySelector('button');
const status = form.querySelector('.status');
button.disabled = false;

form.addEventListener('submit', async (event) => {
  event.preventDefault();
  button.disabled = true;
  status.textContent = 'Sending…';
  let code = 0;
  try {
    const response = await fetch('/api/contact', {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify(Object.fromEntries(new FormData(form))),
    });
    code = response.status;
  } catch {
    code = 0;
  }
  if (code === 202) {
    form.reset();
    status.textContent = 'Message sent. Thank you.';
  } else if (code === 400) {
    status.textContent = 'Not sent. Please check your name, email and message.';
  } else if (code === 429) {
    status.textContent = 'Not sent. Too many messages, please try again in an hour.';
  } else {
    status.textContent = 'Not sent. Please email me using the address on this page.';
  }
  button.disabled = false;
});

// Content is visible by default; only items still below the screen get the entrance.
if ('IntersectionObserver' in window && !matchMedia('(prefers-reduced-motion: reduce)').matches) {
  const observer = new IntersectionObserver((entries) => {
    entries.filter((e) => e.isIntersecting).forEach((e) => {
      e.target.classList.remove('is-waiting');
      observer.unobserve(e.target);
    });
  });
  document.querySelectorAll('.reveal').forEach((el) => {
    if (el.getBoundingClientRect().top > innerHeight) {
      el.classList.add('is-waiting');
      observer.observe(el);
    }
  });
}

// Gold glitter that follows the pointer. Off for reduced motion; idle when the pointer is still.
const canvas = document.querySelector('.glitter');
if (matchMedia('(prefers-reduced-motion: no-preference)').matches) {
  const ctx = canvas.getContext('2d');
  const styles = getComputedStyle(document.documentElement);
  const golds = ['--color-gold-light', '--color-gold-deep', '--color-blush', '--color-rose', '--color-ice'].map((n) => styles.getPropertyValue(n));
  let sparks = [];
  let running = false;
  const resize = () => {
    canvas.width = innerWidth * devicePixelRatio;
    canvas.height = innerHeight * devicePixelRatio;
    ctx.setTransform(devicePixelRatio, 0, 0, devicePixelRatio, 0, 0);
  };
  const draw = () => {
    ctx.clearRect(0, 0, innerWidth, innerHeight);
    sparks = sparks.filter((p) => p.life > 0);
    for (const p of sparks) {
      p.x += p.vx;
      p.y += p.vy;
      p.vy += 0.03;
      p.life -= 0.018;
      const r = p.size * p.life * (0.6 + Math.random() * 0.8);
      ctx.globalAlpha = Math.max(p.life, 0);
      ctx.fillStyle = p.colour;
      ctx.beginPath();
      ctx.moveTo(p.x, p.y - r * 2);
      ctx.lineTo(p.x + r * 0.6, p.y);
      ctx.lineTo(p.x, p.y + r * 2);
      ctx.lineTo(p.x - r * 0.6, p.y);
      ctx.fill();
    }
    running = sparks.length > 0;
    if (running) requestAnimationFrame(draw);
  };
  addEventListener('resize', resize);
  addEventListener('pointermove', (e) => {
    for (let i = 0; i < 3; i += 1) {
      sparks.push({
        x: e.clientX + (Math.random() - 0.5) * 18,
        y: e.clientY + (Math.random() - 0.5) * 18,
        vx: (Math.random() - 0.5) * 1.2,
        vy: (Math.random() - 0.7) * 1.1,
        size: 1 + Math.random() * 2.4,
        life: 1,
        colour: golds[Math.floor(Math.random() * golds.length)],
      });
    }
    sparks = sparks.slice(-240);
    if (!running) {
      running = true;
      requestAnimationFrame(draw);
    }
  });
  resize();
}
