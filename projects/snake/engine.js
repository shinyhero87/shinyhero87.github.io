(function (root) {
  'use strict';
  class SnakeEngine {
    constructor(random = Math.random) { this.random = random; this.reset('easy'); }
    reset(mode) {
      this.mode = mode; this.size = 12; this.score = 0; this.delay = 400;
      this.direction = 'left'; this.nextDirection = 'left'; this.over = false; this.won = false;
      this.snake = Array.from({length: 5}, (_, i) => ({x: 4 + i, y: 4}));
      this.placeFood();
    }
    turn(direction) {
      const opposite = {up: 'down', down: 'up', left: 'right', right: 'left'};
      if (!(direction in opposite) || direction === opposite[this.direction]) return false;
      this.nextDirection = direction; return true;
    }
    placeFood() {
      const free = [];
      for (let y = 0; y < this.size; y++) for (let x = 0; x < this.size; x++) {
        if (!this.snake.some(p => p.x === x && p.y === y)) free.push({x, y});
      }
      this.food = free.length ? free[Math.floor(this.random() * free.length)] : null;
      if (!this.food) { this.over = true; this.won = true; }
    }
    step() {
      if (this.over) return;
      this.direction = this.nextDirection;
      const vectors = {left: [-1, 0], right: [1, 0], up: [0, -1], down: [0, 1]};
      const [dx, dy] = vectors[this.direction];
      const head = {x: this.snake[0].x + dx, y: this.snake[0].y + dy};
      const eating = this.food && head.x === this.food.x && head.y === this.food.y;
      const body = eating ? this.snake : this.snake.slice(0, -1);
      if (head.x < 0 || head.y < 0 || head.x >= this.size || head.y >= this.size ||
          body.some(p => p.x === head.x && p.y === head.y)) { this.over = true; return; }
      this.snake.unshift(head);
      if (eating) {
        this.score += 10;
        if (this.mode === 'hard') this.delay = Math.max(100, this.delay - 20);
        this.placeFood();
      } else this.snake.pop();
    }
  }
  if (typeof module !== 'undefined' && module.exports) module.exports = SnakeEngine;
  else root.SnakeEngine = SnakeEngine;
})(typeof globalThis !== 'undefined' ? globalThis : this);
