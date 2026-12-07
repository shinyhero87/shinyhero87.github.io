(() => {
  'use strict';
  const dialog = document.getElementById('snake-demo');
  const canvas = document.getElementById('snake-board');
  const ctx = canvas.getContext('2d');
  const game = new SnakeEngine();
  const status = document.getElementById('snake-message');
  const pause = document.getElementById('snake-pause');
  const mode = document.getElementById('snake-mode');
  let timer, playing = false, started = false, best = 0, touchStart;
  try { best = Number(localStorage.getItem('portfolio-snake-best')) || 0; } catch {}
  function draw() {
    const cell = canvas.width / game.size;
    ctx.fillStyle = '#211c18'; ctx.fillRect(0, 0, canvas.width, canvas.height);
    ctx.strokeStyle = '#3d332a'; ctx.lineWidth = 1;
    for (let i = 1; i < game.size; i++) {
      ctx.beginPath(); ctx.moveTo(i * cell, 0); ctx.lineTo(i * cell, canvas.height); ctx.stroke();
      ctx.beginPath(); ctx.moveTo(0, i * cell); ctx.lineTo(canvas.width, i * cell); ctx.stroke();
    }
    if (game.food) {
      ctx.fillStyle = '#f4bc87'; ctx.beginPath();
      ctx.arc((game.food.x + .5) * cell, (game.food.y + .5) * cell, cell * .3, 0, Math.PI * 2); ctx.fill();
    }
    game.snake.forEach((p, i) => {
      ctx.fillStyle = i ? '#85b58b' : '#dc795c';
      ctx.fillRect(p.x * cell + 2, p.y * cell + 2, cell - 4, cell - 4);
    });
    const head = game.snake[0], c = cell;
    const eyes = {left: [[.23,.3],[.23,.7]], right: [[.77,.3],[.77,.7]], up: [[.3,.23],[.7,.23]], down: [[.3,.77],[.7,.77]]};
    ctx.fillStyle = '#211c18';
    for (const [x,y] of eyes[game.direction]) ctx.fillRect((head.x+x)*c-2,(head.y+y)*c-2,5,5);
    document.getElementById('snake-score').textContent = game.score;
    document.getElementById('snake-best').textContent = best;
    document.getElementById('snake-speed').textContent = game.delay + ' ms / move';
  }
  function stop() { clearTimeout(timer); playing = false; }
  function tick() {
    game.step();
    if (game.score > best) {
      best = game.score;
      try { localStorage.setItem('portfolio-snake-best', String(best)); } catch {}
    }
    draw();
    if (game.over) {
      stop(); pause.disabled = true;
      status.textContent = (game.won ? 'You filled the board!' : 'Game over!') + ' Score: ' + game.score + '. Choose New game to try again.';
    } else timer = setTimeout(tick, game.delay);
  }
  function resume() {
    if (playing || game.over || !dialog.open) return;
    started = true; playing = true; pause.disabled = false; pause.textContent = 'Pause';
    status.textContent = 'Collect food. Avoid the walls and your tail.';
    timer = setTimeout(tick, game.delay);
  }
  function reset() {
    stop(); started = false; game.reset(mode.value); pause.disabled = true; pause.textContent = 'Pause';
    status.textContent = 'Ready — press an arrow key, WASD, or a direction button to start.'; draw();
  }
  function turn(direction) {
    if (game.over || (started && !playing)) return;
    if (game.turn(direction)) resume();
  }
  function togglePause() {
    if (!started || game.over) return;
    if (playing) { stop(); pause.textContent = 'Resume'; status.textContent = 'Paused. Choose Resume when ready.'; }
    else resume();
  }
  let launchTimer;
  function openGame() {
    clearTimeout(launchTimer);
    document.getElementById('bench-snake')?.classList.remove('is-wiggling');
    if (!dialog.open) dialog.showModal();
    reset(); canvas.focus();
  }
  document.addEventListener('click', event => {
    const launch = event.target.closest('[data-play-snake]');
    if (!launch) return;
    if (launch.id === 'bench-snake' && !window.matchMedia('(prefers-reduced-motion: reduce)').matches) {
      if (launch.classList.contains('is-wiggling')) return;
      launch.classList.add('is-wiggling');
      launchTimer = setTimeout(openGame, 550);
    } else openGame();
  });
  dialog.addEventListener('close', stop);
  document.getElementById('snake-new').addEventListener('click', () => { reset(); canvas.focus(); });
  mode.addEventListener('change', reset);
  pause.addEventListener('click', togglePause);
  dialog.addEventListener('keydown', event => {
    if (event.target.tagName === 'SELECT') return;
    const keys = {ArrowUp:'up', ArrowDown:'down', ArrowLeft:'left', ArrowRight:'right', w:'up', s:'down', a:'left', d:'right'};
    const direction = keys[event.key] || keys[event.key.toLowerCase()];
    if (direction) { event.preventDefault(); turn(direction); }
    if ((event.key === ' ' && event.target === canvas) || event.key.toLowerCase() === 'p') { event.preventDefault(); togglePause(); }
  });
  for (const button of dialog.querySelectorAll('[data-direction]')) {
    button.addEventListener('click', () => turn(button.dataset.direction));
  }
  canvas.addEventListener('pointerdown', event => { touchStart = {x:event.clientX, y:event.clientY}; canvas.setPointerCapture(event.pointerId); });
  canvas.addEventListener('pointerup', event => {
    if (!touchStart) return;
    const dx = event.clientX - touchStart.x, dy = event.clientY - touchStart.y; touchStart = null;
    if (Math.max(Math.abs(dx), Math.abs(dy)) < 12) return;
    turn(Math.abs(dx) > Math.abs(dy) ? (dx > 0 ? 'right' : 'left') : (dy > 0 ? 'down' : 'up'));
  });
  canvas.addEventListener('pointercancel', () => { touchStart = null; });
  document.addEventListener('visibilitychange', () => { if (document.hidden && playing) togglePause(); });
  window.addEventListener('blur', () => { if (playing) togglePause(); });
})();
