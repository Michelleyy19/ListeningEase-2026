/* 英语听力精听站：基于浏览器 Web Speech API 的零文件朗读与精听控制 */

function getRate() {
  var sel = document.getElementById('rateSelect');
  return sel ? parseFloat(sel.value) : 1.0;
}

function pickEnglishVoice() {
  var voices = window.speechSynthesis.getVoices() || [];
  for (var i = 0; i < voices.length; i++) {
    if (/^en-US/i.test(voices[i].lang)) return voices[i];
  }
  for (var j = 0; j < voices.length; j++) {
    if (/^en/i.test(voices[j].lang)) return voices[j];
  }
  return null;
}

/* 播放令牌：每次“停止”或“单句朗读”都会递增，使旧的全篇连播回调失效 */
var playToken = 0;

function speakText(text, rate, onEnd) {
  if (!('speechSynthesis' in window)) {
    alert('当前浏览器不支持语音朗读，请使用 Chrome 或 Edge 打开。');
    return;
  }
  /* 单句朗读（无 onEnd 回调）优先级高于全篇连播：先终止连播并作废旧回调 */
  if (typeof onEnd !== 'function') {
    stopSpeak();
  }
  window.speechSynthesis.cancel();
  var utterance = new SpeechSynthesisUtterance(text);
  utterance.lang = 'en-US';
  utterance.rate = rate || getRate();
  var voice = pickEnglishVoice();
  if (voice) utterance.voice = voice;
  if (typeof onEnd === 'function') {
    utterance.onend = onEnd;
    utterance.onerror = onEnd;
  }
  window.speechSynthesis.speak(utterance);
}

function stopSpeak() {
  playToken++;
  if ('speechSynthesis' in window) window.speechSynthesis.cancel();
  document.querySelectorAll('.sentence.playing').forEach(function (el) {
    el.classList.remove('playing');
  });
  var playAllBtn = document.getElementById('playAllBtn');
  if (playAllBtn) playAllBtn.textContent = '播放全篇';
}

/* 顺序播放全篇句子，并高亮当前句；单句朗读或停止可随时打断 */
function playAll(button) {
  var items = Array.prototype.slice.call(document.querySelectorAll('.sentence'));
  if (!items.length) return;
  stopSpeak();
  var myToken = playToken;
  if (button) button.textContent = '停止播放';
  var index = 0;
  function next() {
    if (myToken !== playToken) return;
    if (index >= items.length) {
      stopSpeak();
      return;
    }
    var current = items[index++];
    document.querySelectorAll('.sentence.playing').forEach(function (el) {
      el.classList.remove('playing');
    });
    current.classList.add('playing');
    current.scrollIntoView({ behavior: 'smooth', block: 'center' });
    var en = current.querySelector('.en');
    var text = en ? en.textContent.trim() : '';
    speakText(text, getRate(), next);
  }
  next();
}

/* 盲听模式：遮罩文字，点“显示原文”逐句揭开 */
function toggleBlindMode(button) {
  var on = document.body.classList.toggle('blind-mode');
  button.textContent = on ? '关闭盲听' : '盲听模式';
  button.classList.toggle('ghost', !on);
  if (on) {
    stopSpeak();
    document.querySelectorAll('.sentence').forEach(function (el) {
      el.classList.remove('revealed');
    });
  }
}

function revealSentence(button) {
  var row = button.closest('.sentence');
  if (row) row.classList.toggle('revealed');
}

/* 收藏表达：展开内联表单并 AJAX 提交 */
function toggleWordForm(button) {
  var row = button.closest('.sentence');
  var form = row ? row.querySelector('.word-form') : null;
  if (form) form.classList.toggle('open');
}

function submitWordForm(form) {
  var data = new FormData(form);
  fetch(form.getAttribute('action'), { method: 'POST', body: data })
    .then(function (r) { return r.text(); })
    .then(function (msg) {
      var box = form.querySelector('.word-msg');
      if (box) box.textContent = msg === 'ok' ? '已加入收藏本' : msg;
      if (msg === 'ok') form.reset();
    })
    .catch(function () {
      var box = form.querySelector('.word-msg');
      if (box) box.textContent = '提交失败，请稍后重试';
    });
  return false;
}
