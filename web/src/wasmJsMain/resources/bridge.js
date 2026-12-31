// Browser helpers for the Kotlin/Wasm frontend. Kept in JS so the Kotlin side
// can call a small, stable surface without depending on incomplete WebGL2 bindings.
(function (g) {
  const DD = (g.DungeonDelver = g.DungeonDelver || {});

  DD.gl = null;
  DD.ids = { next: 1, shader: {}, program: {}, buffer: {}, texture: {}, framebuffer: {}, vao: {}, uniform: {} };

  function id(kind, obj) {
    if (!obj) return 0;
    const i = DD.ids.next++;
    DD.ids[kind][i] = obj;
    return i;
  }

  DD.initGl = function (canvas) {
    const gl = canvas.getContext("webgl2", { alpha: false, antialias: false, premultipliedAlpha: false });
    if (!gl) return false;
    DD.gl = gl;
    return true;
  };

  DD.createShader = (type) => id("shader", DD.gl.createShader(type));
  DD.shaderSource = (shader, source) => DD.gl.shaderSource(DD.ids.shader[shader], source);
  DD.compileShader = (shader) => DD.gl.compileShader(DD.ids.shader[shader]);
  DD.getShaderCompiled = (shader) => !!DD.gl.getShaderParameter(DD.ids.shader[shader], DD.gl.COMPILE_STATUS);
  DD.getShaderInfoLog = (shader) => DD.gl.getShaderInfoLog(DD.ids.shader[shader]) || "";
  DD.deleteShader = (shader) => { DD.gl.deleteShader(DD.ids.shader[shader]); delete DD.ids.shader[shader]; };
  DD.createProgram = () => id("program", DD.gl.createProgram());
  DD.attachShader = (program, shader) => DD.gl.attachShader(DD.ids.program[program], DD.ids.shader[shader]);
  DD.linkProgram = (program) => DD.gl.linkProgram(DD.ids.program[program]);
  DD.getProgramLinked = (program) => !!DD.gl.getProgramParameter(DD.ids.program[program], DD.gl.LINK_STATUS);
  DD.getProgramInfoLog = (program) => DD.gl.getProgramInfoLog(DD.ids.program[program]) || "";
  DD.useProgram = (program) => DD.gl.useProgram(DD.ids.program[program]);
  DD.getUniformLocation = (program, name) => id("uniform", DD.gl.getUniformLocation(DD.ids.program[program], name));
  DD.uniform1i = (location, v) => { if (location) DD.gl.uniform1i(DD.ids.uniform[location], v); };
  DD.uniform1f = (location, v) => { if (location) DD.gl.uniform1f(DD.ids.uniform[location], v); };
  DD.uniform2f = (location, x, y) => { if (location) DD.gl.uniform2f(DD.ids.uniform[location], x, y); };
  DD.uniform4f = (location, x, y, z, w) => { if (location) DD.gl.uniform4f(DD.ids.uniform[location], x, y, z, w); };

  DD.genVertexArray = () => id("vao", DD.gl.createVertexArray());
  DD.bindVertexArray = (vao) => DD.gl.bindVertexArray(vao ? DD.ids.vao[vao] : null);
  DD.genBuffer = () => id("buffer", DD.gl.createBuffer());
  DD.bindBuffer = (target, buffer) => DD.gl.bindBuffer(target, DD.ids.buffer[buffer]);
  DD.bufferData = (target, sizeBytes, bytes, usage) => {
    DD.gl.bufferData(target, bytes ? bytes : sizeBytes, usage);
  };
  DD.bufferSubData = (target, offset, bytes) => DD.gl.bufferSubData(target, offset, bytes);
  DD.vertexAttribPointer = (index, size, type, normalized, stride, offset) =>
    DD.gl.vertexAttribPointer(index, size, type, normalized, stride, offset);
  DD.enableVertexAttribArray = (index) => DD.gl.enableVertexAttribArray(index);
  DD.drawElements = (mode, count, type, offset) => DD.gl.drawElements(mode, count, type, offset);
  DD.drawArrays = (mode, first, count) => DD.gl.drawArrays(mode, first, count);

  DD.genTexture = () => id("texture", DD.gl.createTexture());
  DD.bindTexture = (target, texture) => DD.gl.bindTexture(target, texture ? DD.ids.texture[texture] : null);
  DD.activeTexture = (unit) => DD.gl.activeTexture(unit);
  DD.texParameteri = (target, name, value) => DD.gl.texParameteri(target, name, value);
  DD.texImage2D = (target, level, internalFormat, width, height, format, type, bytes) => {
    DD.gl.texImage2D(target, level, internalFormat, width, height, 0, format, type, bytes || null);
  };
  DD.pixelStorei = (name, value) => DD.gl.pixelStorei(name, value);

  DD.genFramebuffer = () => id("framebuffer", DD.gl.createFramebuffer());
  DD.bindFramebuffer = (target, framebuffer) => DD.gl.bindFramebuffer(target, framebuffer ? DD.ids.framebuffer[framebuffer] : null);
  DD.framebufferTexture2D = (target, attachment, texTarget, texture, level) =>
    DD.gl.framebufferTexture2D(target, attachment, texTarget, DD.ids.texture[texture], level);
  DD.checkFramebufferStatus = (target) => DD.gl.checkFramebufferStatus(target);

  DD.viewport = (x, y, w, h) => DD.gl.viewport(x, y, w, h);
  DD.clearColor = (r, g, b, a) => DD.gl.clearColor(r, g, b, a);
  DD.clear = (mask) => DD.gl.clear(mask);
  DD.enable = (cap) => DD.gl.enable(cap);
  DD.disable = (cap) => DD.gl.disable(cap);
  DD.blendFunc = (src, dst) => DD.gl.blendFunc(src, dst);
  DD.getError = () => DD.gl.getError();

  DD.bytesFromWasm = function (ptr, len) {
    // Filled in from Kotlin by passing a Uint8Array.
    return ptr;
  };

  // --- 2D canvas -----------------------------------------------------------
  DD.ui = null;
  DD.sprites = new Map();

  DD.initUi = function (canvas) {
    DD.ui = canvas.getContext("2d");
    DD.ui.imageSmoothingEnabled = false;
  };

  DD.resizeCanvases = function (world, ui) {
    const dpr = Math.max(1, window.devicePixelRatio || 1);
    const w = Math.max(1, Math.floor(world.clientWidth * dpr));
    const h = Math.max(1, Math.floor(world.clientHeight * dpr));
    if (world.width !== w || world.height !== h) { world.width = w; world.height = h; }
    if (ui.width !== w || ui.height !== h) { ui.width = w; ui.height = h; }
    if (DD.ui) DD.ui.imageSmoothingEnabled = false;
    return w + "," + h;
  };

  function css(color) {
    const a = ((color >>> 24) & 255) / 255;
    const r = (color >>> 16) & 255;
    const gch = (color >>> 8) & 255;
    const b = color & 255;
    return "rgba(" + r + "," + gch + "," + b + "," + a + ")";
  }

  DD.drawColor = (color) => {
    const c = DD.ui;
    c.setTransform(1, 0, 0, 1, 0, 0);
    c.fillStyle = css(color);
    c.fillRect(0, 0, c.canvas.width, c.canvas.height);
  };
  DD.fillRect = (l, t, r, b, color) => {
    DD.ui.fillStyle = css(color);
    DD.ui.fillRect(l, t, r - l, b - t);
  };
  DD.strokeRect = (l, t, r, b, color, sw) => {
    DD.ui.strokeStyle = css(color);
    DD.ui.lineWidth = sw;
    DD.ui.strokeRect(l + sw / 2, t + sw / 2, r - l - sw, b - t - sw);
  };
  DD.drawText = (text, x, y, size, color, align) => {
    const c = DD.ui;
    c.font = "bold " + size + "px monospace";
    c.fillStyle = css(color);
    c.textAlign = align;
    c.textBaseline = "alphabetic";
    c.fillText(text, x, y);
  };
  DD.measureText = (text, size) => {
    DD.ui.font = "bold " + size + "px monospace";
    return DD.ui.measureText(text).width;
  };
  DD.breakText = (text, size, maxWidth) => {
    DD.ui.font = "bold " + size + "px monospace";
    if (DD.ui.measureText(text).width <= maxWidth) return text.length;
    let lo = 0, hi = text.length;
    while (lo < hi) {
      const mid = Math.ceil((lo + hi) / 2);
      if (DD.ui.measureText(text.slice(0, mid)).width <= maxWidth) lo = mid;
      else hi = mid - 1;
    }
    return lo;
  };
  DD.drawSprite = (key, pixels, w, h, l, t, r, b) => {
    let canvas = DD.sprites.get(key);
    if (!canvas) {
      canvas = document.createElement("canvas");
      canvas.width = w; canvas.height = h;
      const ctx = canvas.getContext("2d");
      const img = ctx.createImageData(w, h);
      for (let i = 0; i < pixels.length; i++) {
        const c = pixels[i] >>> 0;
        img.data[i * 4] = (c >>> 16) & 255;
        img.data[i * 4 + 1] = (c >>> 8) & 255;
        img.data[i * 4 + 2] = c & 255;
        img.data[i * 4 + 3] = (c >>> 24) & 255;
      }
      ctx.putImageData(img, 0, 0);
      DD.sprites.set(key, canvas);
    }
    DD.ui.imageSmoothingEnabled = false;
    DD.ui.drawImage(canvas, l, t, r - l, b - t);
  };
  DD.save = () => DD.ui.save();
  DD.restore = () => DD.ui.restore();
  DD.clipRect = (l, t, r, b) => {
    DD.ui.beginPath();
    DD.ui.rect(l, t, r - l, b - t);
    DD.ui.clip();
  };
  DD.rotate = (deg, px, py) => {
    DD.ui.translate(px, py);
    DD.ui.rotate(deg * Math.PI / 180);
    DD.ui.translate(-px, -py);
  };
  DD.clearUi = () => {
    const c = DD.ui;
    c.setTransform(1, 0, 0, 1, 0, 0);
    c.clearRect(0, 0, c.canvas.width, c.canvas.height);
  };

  // --- storage / time ------------------------------------------------------
  DD.loadSlot = (slot) => localStorage.getItem("dd-save-" + slot);
  DD.saveSlot = (slot, text) => localStorage.setItem("dd-save-" + slot, text);
  DD.deleteSlot = (slot) => localStorage.removeItem("dd-save-" + slot);
  DD.pref = (key, fallback) => {
    const v = localStorage.getItem("dd-pref-" + key);
    return v == null ? fallback : v;
  };
  DD.setPref = (key, value) => localStorage.setItem("dd-pref-" + key, value);
  DD.now = () => Date.now();
  DD.formatTime = (ms) => {
    const d = new Date(ms);
    const months = ["Jan","Feb","Mar","Apr","May","Jun","Jul","Aug","Sep","Oct","Nov","Dec"];
    const hh = String(d.getHours()).padStart(2, "0");
    const mm = String(d.getMinutes()).padStart(2, "0");
    return months[d.getMonth()] + " " + d.getDate() + ", " + hh + ":" + mm;
  };

  // --- audio ---------------------------------------------------------------
  DD.audio = null;
  DD.sfx = {};
  DD.music = {};
  DD.musicNode = null;
  DD.musicGain = null;
  DD.wantedTrack = null;

  DD.ensureAudio = function () {
    if (!DD.audio) DD.audio = new (window.AudioContext || window.webkitAudioContext)();
    if (DD.audio.state === "suspended") DD.audio.resume();
    return DD.audio;
  };
  DD.setSfx = function (name, samples, rate) {
    const ctx = DD.ensureAudio();
    const buf = ctx.createBuffer(1, samples.length, rate);
    buf.copyToChannel(samples, 0);
    DD.sfx[name] = buf;
  };
  DD.setMusic = function (name, samples, rate) {
    const ctx = DD.ensureAudio();
    const buf = ctx.createBuffer(1, samples.length, rate);
    buf.copyToChannel(samples, 0);
    DD.music[name] = buf;
  };
  DD.playSfx = function (name, volume, rate) {
    const ctx = DD.ensureAudio();
    const buf = DD.sfx[name];
    if (!buf) return;
    const src = ctx.createBufferSource();
    src.buffer = buf;
    src.playbackRate.value = rate;
    const g = ctx.createGain();
    g.gain.value = volume;
    src.connect(g); g.connect(ctx.destination);
    src.start();
  };
  DD.playMusic = function (name, loop, volume) {
    const ctx = DD.ensureAudio();
    if (DD.musicNode) {
      try { DD.musicNode.stop(); } catch (e) {}
      DD.musicNode = null;
    }
    if (!name) return;
    const buf = DD.music[name];
    if (!buf) { DD.wantedTrack = name; return; }
    const src = ctx.createBufferSource();
    src.buffer = buf;
    src.loop = !!loop;
    const g = ctx.createGain();
    g.gain.value = volume;
    src.connect(g); g.connect(ctx.destination);
    src.start();
    DD.musicNode = src;
    DD.musicGain = g;
    DD.wantedTrack = name;
  };
  DD.stopMusic = function () { DD.playMusic(null, false, 0); };

  // --- name dialog ---------------------------------------------------------
  DD.hideHint = function () {
    const hint = document.getElementById("hint");
    if (hint) hint.classList.add("hidden");
  };
  setTimeout(() => DD.hideHint(), 6000);

  DD.askName = function (current, cb) {
    const box = document.getElementById("nameBox");
    const input = document.getElementById("nameInput");
    input.value = current;
    box.classList.add("open");
    input.focus();
    input.select();
    const close = (ok) => {
      box.classList.remove("open");
      document.getElementById("nameOk").onclick = null;
      document.getElementById("nameCancel").onclick = null;
      if (ok) cb((input.value || "").trim() || current);
    };
    document.getElementById("nameOk").onclick = () => close(true);
    document.getElementById("nameCancel").onclick = () => close(false);
    input.onkeydown = (e) => {
      if (e.key === "Enter") close(true);
      if (e.key === "Escape") close(false);
    };
  };
})(window);
