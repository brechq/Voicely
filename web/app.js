(() => {
  const LANGUAGES = [
    { code: "en", name: "English", short: "EN", quick: true },
    { code: "ms", name: "Bahasa Melayu", short: "MS", quick: true },
    { code: "id", name: "Indonesian", short: "ID", quick: true },
    { code: "ja", name: "Japanese", short: "JA", quick: true },
    { code: "zh", name: "Mandarin", short: "ZH", quick: true },
    { code: "es", name: "Spanish", short: "ES", quick: true },
    { code: "ar", name: "Arabic", short: "AR", quick: true },
    { code: "ko", name: "Korean", short: "KO", quick: true },
    { code: "af", name: "Afrikaans", short: "AF" },
    { code: "sq", name: "Albanian", short: "SQ" },
    { code: "am", name: "Amharic", short: "AM" },
    { code: "hy", name: "Armenian", short: "HY" },
    { code: "as", name: "Assamese", short: "AS" },
    { code: "az", name: "Azerbaijani", short: "AZ" },
    { code: "ba", name: "Bashkir", short: "BA" },
    { code: "eu", name: "Basque", short: "EU" },
    { code: "be", name: "Belarusian", short: "BE" },
    { code: "bn", name: "Bengali", short: "BN" },
    { code: "bs", name: "Bosnian", short: "BS" },
    { code: "br", name: "Breton", short: "BR" },
    { code: "bg", name: "Bulgarian", short: "BG" },
    { code: "ca", name: "Catalan", short: "CA" },
    { code: "hr", name: "Croatian", short: "HR" },
    { code: "cs", name: "Czech", short: "CS" },
    { code: "da", name: "Danish", short: "DA" },
    { code: "nl", name: "Dutch", short: "NL" },
    { code: "et", name: "Estonian", short: "ET" },
    { code: "fo", name: "Faroese", short: "FO" },
    { code: "fi", name: "Finnish", short: "FI" },
    { code: "fr", name: "French", short: "FR" },
    { code: "gl", name: "Galician", short: "GL" },
    { code: "ka", name: "Georgian", short: "KA" },
    { code: "de", name: "German", short: "DE" },
    { code: "el", name: "Greek", short: "EL" },
    { code: "gu", name: "Gujarati", short: "GU" },
    { code: "ht", name: "Haitian Creole", short: "HT" },
    { code: "ha", name: "Hausa", short: "HA" },
    { code: "haw", name: "Hawaiian", short: "HAW" },
    { code: "he", name: "Hebrew", short: "HE" },
    { code: "hi", name: "Hindi", short: "HI" },
    { code: "hu", name: "Hungarian", short: "HU" },
    { code: "is", name: "Icelandic", short: "IS" },
    { code: "it", name: "Italian", short: "IT" },
    { code: "jw", name: "Javanese", short: "JW" },
    { code: "kn", name: "Kannada", short: "KN" },
    { code: "kk", name: "Kazakh", short: "KK" },
    { code: "km", name: "Khmer", short: "KM" },
    { code: "lo", name: "Lao", short: "LO" },
    { code: "la", name: "Latin", short: "LA" },
    { code: "lv", name: "Latvian", short: "LV" },
    { code: "ln", name: "Lingala", short: "LN" },
    { code: "lt", name: "Lithuanian", short: "LT" },
    { code: "lb", name: "Luxembourgish", short: "LB" },
    { code: "mk", name: "Macedonian", short: "MK" },
    { code: "mg", name: "Malagasy", short: "MG" },
    { code: "ml", name: "Malayalam", short: "ML" },
    { code: "mt", name: "Maltese", short: "MT" },
    { code: "mi", name: "Maori", short: "MI" },
    { code: "mr", name: "Marathi", short: "MR" },
    { code: "mn", name: "Mongolian", short: "MN" },
    { code: "my", name: "Myanmar", short: "MY" },
    { code: "ne", name: "Nepali", short: "NE" },
    { code: "no", name: "Norwegian", short: "NO" },
    { code: "nn", name: "Nynorsk", short: "NN" },
    { code: "oc", name: "Occitan", short: "OC" },
    { code: "ps", name: "Pashto", short: "PS" },
    { code: "fa", name: "Persian", short: "FA" },
    { code: "pl", name: "Polish", short: "PL" },
    { code: "pt", name: "Portuguese", short: "PT" },
    { code: "pa", name: "Punjabi", short: "PA" },
    { code: "ro", name: "Romanian", short: "RO" },
    { code: "ru", name: "Russian", short: "RU" },
    { code: "sa", name: "Sanskrit", short: "SA" },
    { code: "sr", name: "Serbian", short: "SR" },
    { code: "sn", name: "Shona", short: "SN" },
    { code: "sd", name: "Sindhi", short: "SD" },
    { code: "si", name: "Sinhala", short: "SI" },
    { code: "sk", name: "Slovak", short: "SK" },
    { code: "sl", name: "Slovenian", short: "SL" },
    { code: "so", name: "Somali", short: "SO" },
    { code: "su", name: "Sundanese", short: "SU" },
    { code: "sw", name: "Swahili", short: "SW" },
    { code: "sv", name: "Swedish", short: "SV" },
    { code: "tl", name: "Tagalog", short: "TL" },
    { code: "tg", name: "Tajik", short: "TG" },
    { code: "ta", name: "Tamil", short: "TA" },
    { code: "tt", name: "Tatar", short: "TT" },
    { code: "te", name: "Telugu", short: "TE" },
    { code: "th", name: "Thai", short: "TH" },
    { code: "bo", name: "Tibetan", short: "BO" },
    { code: "tr", name: "Turkish", short: "TR" },
    { code: "tk", name: "Turkmen", short: "TK" },
    { code: "uk", name: "Ukrainian", short: "UK" },
    { code: "ur", name: "Urdu", short: "UR" },
    { code: "uz", name: "Uzbek", short: "UZ" },
    { code: "vi", name: "Vietnamese", short: "VI" },
    { code: "cy", name: "Welsh", short: "CY" },
    { code: "yi", name: "Yiddish", short: "YI" },
    { code: "yo", name: "Yoruba", short: "YO" }
  ];

  const SAMPLES = {
    en: "Ship the quantized Whisper small build before Friday. Measure device memory on first launch so light, balanced, and heavy models match the phone automatically.",
    auto: "Ship the quantized Whisper small build before Friday. Verify multilingual auto detection across English and Bahasa Melayu notes.",
    ms: "Uji papan kekunci suara luar talian pada peranti Android sebelum hari Jumaat dan semak penggunaan memori model.",
    id: "Pastikan model Whisper berjalan lancar tanpa koneksi internet dan simpan transkrip ke dalam catatan lokal.",
    ja: "金曜日の前にローカル音声認識モデルのメモリ使用量を確認して、キーボード入力をテストします。",
    es: "Verifica el teclado de voz sin conexión antes del viernes y guarda las notas localmente en el dispositivo.",
    zh: "请在周五前测试离线语音输入法并检查不同量化模型的内存占用。",
    ar: "تحقق من أداء لوحة المفاتيح الصوتية دون اتصال بالإنترنت واحفظ الملاحظات محليًا على الجهاز.",
    ko: "금요일 전까지 오프라인 음성 키보드 동작과 모델 메모리 사용량을 확인하세요."
  };

  const IME_SAMPLES = [
    "I can send the updated APK tonight.",
    "Let's test the 123 keypad after lunch.",
    "All transcription stayed on-device."
  ];

  const MODELS = [
    { id: "base", tier: "LIGHT", name: "Whisper Base", shortName: "Base", sizeMb: 60, format: "GGML Q5_1", summary: "60 MB · Fastest replies · Best for older phones", available: true, group: "tier", state: "idle", progress: 0 },
    { id: "small", tier: "BALANCED", name: "Whisper Small", shortName: "Small", sizeMb: 190, format: "GGML Q5_1", summary: "190 MB · Recommended · Good speed and accuracy", available: true, group: "tier", state: "installed", progress: 100 },
    { id: "turbo", tier: "HEAVY", name: "Large v3 Turbo", shortName: "Turbo", sizeMb: 574, format: "GGML Q5_0", summary: "574 MB · Most accurate · Uses more memory", available: true, group: "tier", state: "idle", progress: 0 },
    { id: "tiny", name: "Whisper Tiny", shortName: "Tiny", sizeMb: 32, format: "GGML Q5_1", summary: "32 MB · GGML Q5_1 · Ultra light", available: true, group: "var", state: "idle", progress: 0 },
    { id: "medium", name: "Whisper Medium", shortName: "Medium", sizeMb: 539, format: "GGML Q5_0", summary: "539 MB · GGML Q5_0 · High accuracy", available: true, group: "var", state: "idle", progress: 0 },
    { id: "sensevoice", name: "SenseVoice Small", sizeMb: 158, format: "ONNX Int8", summary: "158 MB · ONNX Int8 · Asian + Multi", available: false, group: "var", reason: "SenseVoice Small uses ONNX Int8 archives and requires a separate runtime (such as sherpa-onnx). This Voicely build bundles whisper.cpp (GGML) only." },
    { id: "parakeet", name: "Parakeet TDT 0.6B", sizeMb: 640, format: "ONNX Int8", summary: "640 MB · ONNX Int8 · Streaming", available: false, group: "var", reason: "Parakeet TDT 0.6B uses ONNX Transducer archives and requires a separate runtime (such as sherpa-onnx). This Voicely build bundles whisper.cpp (GGML) only." }
  ];

  const state = {
    screen: "record",
    language: "auto",
    activeModelId: "small",
    committed: "",
    partial: "",
    isRecording: false,
    isImeRecording: false,
    recSeconds: 0,
    imeSeconds: 0,
    imeSampleIdx: 0,
    ramGb: 8,
    cpuCores: 8,
    speed: "High",
    matchedTiers: 3,
    notes: [
      {
        id: 1,
        title: "Release checklist",
        content: "Ship the quantized Whisper small build before Friday. Verify 123 numeric dictation inside messaging apps.",
        lang: "EN",
        model: "Whisper Small",
        time: "27 Dec · 18:40"
      }
    ],
    nextNoteId: 2
  };

  let recTimer = null;
  let recStreamTimer = null;
  let imeTimer = null;
  let imeStreamTimer = null;
  let waveFrameTimer = null;
  let toastTimer = null;
  let downloadTimers = new Map();
  let liveAudio = { stream: null, ctx: null, analyser: null, data: null, speech: null };

  const $ = (id) => document.getElementById(id);

  function langInfo(code) {
    if (code === "auto") return { code: "auto", name: "Multilingual (Auto)", short: "AUTO" };
    return LANGUAGES.find((l) => l.code === code) || { code: "en", name: "English", short: "EN" };
  }

  function activeModel() {
    return MODELS.find((m) => m.id === state.activeModelId && m.state === "installed") || null;
  }

  function formatTimer(sec) {
    const m = String(Math.floor(sec / 60)).padStart(2, "0");
    const s = String(sec % 60).padStart(2, "0");
    return `${m}:${s}`;
  }

  function showToast(msg) {
    const el = $("phoneToast");
    el.textContent = msg;
    el.classList.add("is-visible");
    clearTimeout(toastTimer);
    toastTimer = setTimeout(() => el.classList.remove("is-visible"), 2200);
  }

  function buildWaveform(containerId, count) {
    const el = $(containerId);
    el.innerHTML = "";
    for (let i = 0; i < count; i++) {
      const bar = document.createElement("span");
      bar.className = "wave-bar";
      el.appendChild(bar);
    }
  }

  function updateWaveformBars(containerId, active, levelOverride = null) {
    const container = $(containerId);
    if (!container) return;
    container.classList.toggle("is-active", active);
    const bars = container.children;
    const mid = (bars.length - 1) / 2;
    for (let i = 0; i < bars.length; i++) {
      const bar = bars[i];
      if (!active) {
        bar.style.height = "5px";
        bar.classList.remove("is-lit");
        continue;
      }
      const env = 1 - Math.abs((i - mid) / mid) * 0.45;
      const base = levelOverride !== null
        ? Math.min(1, Math.max(0.08, levelOverride * (0.45 + Math.random() * 0.85)))
        : 0.14 + Math.random() * 0.82;
      const px = Math.round(5 + base * env * 28);
      bar.style.height = `${px}px`;
      bar.classList.toggle("is-lit", base > 0.22);
    }
  }

  function ensureWaveLoop() {
    if (waveFrameTimer) return;
    waveFrameTimer = setInterval(() => {
      if (!state.isRecording && !state.isImeRecording) {
        clearInterval(waveFrameTimer);
        waveFrameTimer = null;
        return;
      }
      let level = null;
      if (liveAudio.analyser && liveAudio.data) {
        liveAudio.analyser.getByteTimeDomainData(liveAudio.data);
        let sum = 0;
        for (let i = 0; i < liveAudio.data.length; i++) {
          const v = (liveAudio.data[i] - 128) / 128;
          sum += v * v;
        }
        level = Math.min(1, Math.sqrt(sum / liveAudio.data.length) * 4.5);
      }
      if (state.isRecording) updateWaveformBars("recordWaveform", true, level);
      if (state.isImeRecording) updateWaveformBars("imeWaveform", true, level);
    }, 115);
  }

  async function startLiveMicIfRequested(onTranscript) {
    if (!$("liveMicToggle").checked) return false;
    if (!navigator.mediaDevices || !navigator.mediaDevices.getUserMedia) {
      showToast("Browser mic unavailable — using simulated preview.");
      return false;
    }
    try {
      const stream = await navigator.mediaDevices.getUserMedia({ audio: true });
      const AudioCtx = window.AudioContext || window.webkitAudioContext;
      const ctx = new AudioCtx();
      const src = ctx.createMediaStreamSource(stream);
      const analyser = ctx.createAnalyser();
      analyser.fftSize = 256;
      src.connect(analyser);
      liveAudio.stream = stream;
      liveAudio.ctx = ctx;
      liveAudio.analyser = analyser;
      liveAudio.data = new Uint8Array(analyser.frequencyBinCount);

      const SpeechRec = window.SpeechRecognition || window.webkitSpeechRecognition;
      if (SpeechRec) {
        const rec = new SpeechRec();
        rec.continuous = true;
        rec.interimResults = true;
        rec.lang = state.language === "auto" ? "en-US" : state.language;
        rec.onresult = (evt) => {
          let finalStr = "";
          let interim = "";
          for (let i = evt.resultIndex; i < evt.results.length; i++) {
            const t = evt.results[i][0].transcript;
            if (evt.results[i].isFinal) finalStr += t + " ";
            else interim += t;
          }
          onTranscript(finalStr.trim(), interim.trim());
        };
        rec.onerror = () => {};
        rec.start();
        liveAudio.speech = rec;
      }
      return true;
    } catch {
      showToast("Mic blocked — using simulated preview.");
      return false;
    }
  }

  function stopLiveMic() {
    if (liveAudio.speech) {
      try { liveAudio.speech.stop(); } catch {}
      liveAudio.speech = null;
    }
    if (liveAudio.stream) {
      liveAudio.stream.getTracks().forEach((t) => t.stop());
      liveAudio.stream = null;
    }
    if (liveAudio.ctx) {
      try { liveAudio.ctx.close(); } catch {}
      liveAudio.ctx = null;
    }
    liveAudio.analyser = null;
    liveAudio.data = null;
  }

  function stopAllRecording() {
    if (state.isRecording) toggleRecording(true);
    if (state.isImeRecording) toggleImeRecording(true);
  }

  function switchScreen(name) {
    if (name !== state.screen) stopAllRecording();
    state.screen = name;

    document.querySelectorAll(".phone-screen").forEach((s) => {
      s.classList.toggle("is-active", s.dataset.screen === name);
    });

    const activeTab = name === "setup" ? "models" : name;
    $("phoneBottomNav").style.display = name === "ime" ? "none" : "grid";
    document.querySelectorAll(".phone-nav-btn").forEach((b) => {
      b.classList.toggle("is-active", b.dataset.tab === activeTab);
    });

    document.querySelectorAll(".demo-pill[data-open-screen]").forEach((p) => {
      p.setAttribute("aria-pressed", p.dataset.openScreen === name ? "true" : "false");
    });

    $("phoneStatusBar").classList.toggle("is-white", name === "ime");
    renderSyncedMeta();
  }

  function renderSyncedMeta() {
    const info = langInfo(state.language);
    const model = activeModel();
    $("langQuickBtn").textContent = info.short;
    $("imeLocaleLabel").textContent = info.short;
    $("recordLangEngine").textContent = model ? `${info.short} · On-device` : "No model";
    $("imeModelChip").textContent = model ? model.name : "Select model";
    $("phoneActiveModelStatus").textContent = model ? model.shortName : "No model";
    $("modelsLangPill").textContent = state.language === "auto" ? "Multilingual" : info.name;
  }

  function renderTranscript() {
    const committedEl = $("committedText");
    const partialEl = $("partialText");
    const placeholder = $("transcriptPlaceholder");
    const hasCommitted = state.committed.trim().length > 0;
    const hasPartial = state.partial.trim().length > 0;

    committedEl.hidden = !hasCommitted;
    committedEl.textContent = state.committed;
    partialEl.hidden = !hasPartial;
    partialEl.textContent = state.partial;
    placeholder.hidden = hasCommitted || hasPartial;

    $("copyTranscriptBtn").disabled = !(hasCommitted || hasPartial);
    $("clearTranscriptBtn").disabled = !(hasCommitted || hasPartial);
    $("saveNoteBtn").disabled = !hasCommitted;

    const sc = $("transcriptScroll");
    sc.scrollTop = sc.scrollHeight;
  }

  function setOrbIcon(btn, recording) {
    if (recording) {
      btn.innerHTML = '<span class="stop-glyph" aria-hidden="true"></span>';
      btn.setAttribute("aria-label", "Stop recording");
    } else {
      const sz = btn.classList.contains("record-orb--ime") ? 24 : 28;
      btn.innerHTML = `<svg width="${sz}" height="${sz}" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.9" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true"><rect x="9" y="3" width="6" height="12" rx="3"/><path d="M5.5 11.5a6.5 6.5 0 0 0 13 0M12 18v3m-3 0h6"/></svg>`;
      btn.setAttribute("aria-label", "Start recording");
    }
  }

  async function toggleRecording(forceStop = false) {
    if (state.isRecording || forceStop) {
      if (!state.isRecording) return;
      state.isRecording = false;
      clearInterval(recTimer);
      clearInterval(recStreamTimer);
      stopLiveMic();
      updateWaveformBars("recordWaveform", false);
      setOrbIcon($("recordOrbBtn"), false);
      $("recordStatus").classList.remove("is-rec");
      $("recordStatus").textContent = "READY";
      if (state.partial.trim()) {
        state.committed = `${state.committed} ${state.partial}`.trim();
        state.partial = "";
      }
      renderTranscript();
      return;
    }

    if (!activeModel()) {
      showToast("Download a model in the Models tab first.");
      return;
    }

    state.isRecording = true;
    state.recSeconds = 0;
    state.partial = "";
    setOrbIcon($("recordOrbBtn"), true);
    $("recordStatus").classList.add("is-rec");
    $("recordStatus").innerHTML = `<span class="rec-dot"></span>REC 00:00`;
    ensureWaveLoop();

    recTimer = setInterval(() => {
      state.recSeconds++;
      $("recordStatus").innerHTML = `<span class="rec-dot"></span>REC ${formatTimer(state.recSeconds)}`;
    }, 1000);

    const usingLive = await startLiveMicIfRequested((fin, interim) => {
      if (fin) state.committed = `${state.committed} ${fin}`.trim();
      state.partial = interim;
      renderTranscript();
    });

    if (!usingLive) {
      const sample = (SAMPLES[state.language] || SAMPLES.en).split(" ");
      let idx = 0;
      recStreamTimer = setInterval(() => {
        if (!state.isRecording) return;
        idx = Math.min(sample.length, idx + 2);
        state.partial = sample.slice(0, idx).join(" ");
        renderTranscript();
        if (idx >= sample.length) {
          toggleRecording(true);
          showToast("Transcript finalized on-device.");
        }
      }, 340);
    }
  }

  async function toggleImeRecording(forceStop = false) {
    if (state.isImeRecording || forceStop) {
      if (!state.isImeRecording) return;
      state.isImeRecording = false;
      clearInterval(imeTimer);
      clearInterval(imeStreamTimer);
      stopLiveMic();
      updateWaveformBars("imeWaveform", false);
      setOrbIcon($("imeOrbBtn"), false);
      $("imeStatus").classList.remove("is-rec");
      $("imeStatus").textContent = "TAP TO SPEAK";
      return;
    }

    if (!activeModel()) {
      showToast("Download a model in Local Models first.");
      return;
    }

    state.isImeRecording = true;
    state.imeSeconds = 0;
    setOrbIcon($("imeOrbBtn"), true);
    $("imeStatus").classList.add("is-rec");
    $("imeStatus").textContent = "LISTENING · 00:00";
    ensureWaveLoop();

    imeTimer = setInterval(() => {
      state.imeSeconds++;
      $("imeStatus").textContent = `LISTENING · ${formatTimer(state.imeSeconds)}`;
    }, 1000);

    const usingLive = await startLiveMicIfRequested((fin, interim) => {
      const inp = $("composerInput");
      if (fin) inp.value = `${inp.value} ${fin}`.trim();
      else if (interim) inp.placeholder = interim;
    });

    if (!usingLive) {
      const phrase = IME_SAMPLES[state.imeSampleIdx % IME_SAMPLES.length];
      state.imeSampleIdx++;
      const words = phrase.split(" ");
      let idx = 0;
      const inp = $("composerInput");
      const base = inp.value.trim();
      imeStreamTimer = setInterval(() => {
        if (!state.isImeRecording) return;
        idx++;
        inp.value = `${base} ${words.slice(0, idx).join(" ")}`.trim();
        if (idx >= words.length) {
          toggleImeRecording(true);
        }
      }, 280);
    }
  }

  function sendComposerMessage() {
    const inp = $("composerInput");
    const text = inp.value.trim();
    if (!text) return;
    const bubble = document.createElement("div");
    bubble.className = "bubble bubble--out";
    bubble.textContent = text;
    $("chatThread").appendChild(bubble);
    $("chatThread").scrollTop = $("chatThread").scrollHeight;
    inp.value = "";
    inp.placeholder = "Dictate or tap Done…";
  }

  function renderNumericKeypad() {
    const r1 = ["1","2","3","4","5","6","7","8","9","0"];
    const r2 = ["@","#","$","%","&","-","+","(",")"];
    const r3 = [",",".","?","!","'",'"',":",";"];
    [["numRow1", r1], ["numRow2", r2], ["numRow3", r3]].forEach(([id, keys]) => {
      const row = $(id);
      row.innerHTML = "";
      keys.forEach((k) => {
        const b = document.createElement("button");
        b.type = "button";
        b.className = "ime-key ime-key--sm";
        b.textContent = k;
        b.dataset.insert = k;
        row.appendChild(b);
      });
    });
  }

  function openModal(title, bodyEl) {
    $("phoneModalTitle").textContent = title;
    const body = $("phoneModalBody");
    body.innerHTML = "";
    body.appendChild(bodyEl);
    $("phoneModalBackdrop").hidden = false;
  }

  function closeModal() {
    $("phoneModalBackdrop").hidden = true;
  }

  function openLanguageModal() {
    const wrap = document.createElement("div");
    wrap.style.display = "flex";
    wrap.style.flexDirection = "column";
    wrap.style.gap = "8px";

    const search = document.createElement("input");
    search.type = "search";
    search.className = "p-input";
    search.placeholder = "Search 99 languages";
    wrap.appendChild(search);

    const list = document.createElement("div");
    list.style.display = "flex";
    list.style.flexDirection = "column";
    list.style.gap = "4px";
    wrap.appendChild(list);

    function draw(q) {
      list.innerHTML = "";
      const needle = q.trim().toLowerCase();
      const items = [];
      if (!needle) items.push({ code: "auto", name: "Multilingual (Auto)", short: "AUTO" });
      LANGUAGES.filter((l) =>
        !needle || l.name.toLowerCase().includes(needle) || l.code.toLowerCase() === needle
      ).slice(0, 24).forEach((l) => items.push(l));

      items.forEach((item) => {
        const b = document.createElement("button");
        b.type = "button";
        b.className = "p-btn";
        b.style.justifyContent = "space-between";
        b.style.background = state.language === item.code ? "#EFECE9" : "#FFFFFF";
        b.innerHTML = `<span>${item.name}</span><span class="mono" style="font-size:10px;color:#57534E;">${item.short}</span>`;
        b.onclick = () => {
          state.language = item.code;
          renderSyncedMeta();
          renderSetup();
          closeModal();
        };
        list.appendChild(b);
      });
    }

    search.addEventListener("input", () => draw(search.value));
    draw("");
    openModal("Spoken Language", wrap);
  }

  function renderSetup() {
    $("benchRam").textContent = `${state.ramGb} GB`;
    $("benchCpu").textContent = `${state.cpuCores} Cores`;
    $("benchSpeed").textContent = state.speed;
    $("viewMatchedBtn").textContent = `View ${state.matchedTiers} Matched Model${state.matchedTiers === 1 ? "" : "s"}`;
    $("modelsSpecStrip").textContent = `${state.ramGb} GB RAM · ${state.cpuCores} Cores · ${state.matchedTiers} tiers matched`;

    const isAuto = state.language === "auto";
    $("setupAutoBtn").classList.toggle("is-selected", isAuto);
    $("setupAutoCheck").style.visibility = isAuto ? "visible" : "hidden";

    const chips = $("setupLangChips");
    chips.innerHTML = "";
    LANGUAGES.filter((l) => l.quick).forEach((l) => {
      const b = document.createElement("button");
      b.type = "button";
      b.className = `lang-chip${state.language === l.code ? " is-selected" : ""}`;
      b.textContent = l.name;
      b.onclick = () => {
        state.language = l.code;
        renderSyncedMeta();
        renderSetup();
      };
      chips.appendChild(b);
    });
    const more = document.createElement("button");
    more.type = "button";
    more.className = "lang-chip lang-chip--tonal";
    more.textContent = "+91 more";
    more.onclick = openLanguageModal;
    chips.appendChild(more);
  }

  function startModelDownload(model) {
    if (!model.available) {
      const p = document.createElement("div");
      p.innerHTML = `<p style="margin:0 0 8px;font-size:13px;color:#57534E;">${model.reason}</p><p class="mono" style="margin:0;font-size:11px;">Format: ${model.format}</p>`;
      openModal(`${model.name} unavailable`, p);
      return;
    }
    if (downloadTimers.has(model.id)) return;
    model.state = "downloading";
    model.progress = 8;
    renderModels();
    const timer = setInterval(() => {
      model.progress = Math.min(100, model.progress + 18);
      if (model.progress >= 100) {
        clearInterval(timer);
        downloadTimers.delete(model.id);
        model.state = "installed";
        if (!activeModel()) state.activeModelId = model.id;
        showToast(`${model.name} installed offline.`);
      }
      renderModels();
      renderSyncedMeta();
    }, 240);
    downloadTimers.set(model.id, timer);
  }

  function cancelModelDownload(model) {
    const t = downloadTimers.get(model.id);
    if (t) { clearInterval(t); downloadTimers.delete(model.id); }
    model.state = "idle";
    model.progress = 0;
    renderModels();
  }

  function removeModel(model) {
    const wrap = document.createElement("div");
    wrap.style.display = "flex";
    wrap.style.flexDirection = "column";
    wrap.style.gap = "10px";
    wrap.innerHTML = `<p style="margin:0;font-size:13px;color:#57534E;">Free ${model.sizeMb} MB of simulated storage?</p>`;
    const row = document.createElement("div");
    row.style.display = "flex";
    row.style.gap = "8px";
    const cancel = document.createElement("button");
    cancel.type = "button";
    cancel.className = "p-btn p-btn--grow";
    cancel.textContent = "Cancel";
    cancel.onclick = closeModal;
    const del = document.createElement("button");
    del.type = "button";
    del.className = "p-btn p-btn--grow";
    del.style.background = "#DC2626";
    del.style.color = "#FFFFFF";
    del.textContent = "Remove";
    del.onclick = () => {
      model.state = "idle";
      model.progress = 0;
      if (state.activeModelId === model.id) {
        const next = MODELS.find((m) => m.state === "installed");
        state.activeModelId = next ? next.id : null;
      }
      closeModal();
      renderModels();
      renderSyncedMeta();
      showToast(`Removed ${model.name}.`);
    };
    row.append(cancel, del);
    wrap.appendChild(row);
    openModal(`Remove ${model.name}?`, wrap);
  }

  function renderModels() {
    const tierEl = $("recommendedModelsList");
    tierEl.innerHTML = "";
    MODELS.filter((m) => m.group === "tier").forEach((m) => {
      const selected = state.activeModelId === m.id && m.state === "installed";
      const card = document.createElement("div");
      card.className = `p-card${selected ? " p-card--selected" : ""}`;
      if (m.state === "installed") {
        card.style.cursor = "pointer";
        card.onclick = (e) => {
          if (e.target.closest("button")) return;
          state.activeModelId = m.id;
          renderModels();
          renderSyncedMeta();
          showToast(`Active model set to ${m.name}.`);
        };
      }

      const top = document.createElement("div");
      top.className = "p-row-between";
      const left = document.createElement("div");
      left.style.display = "flex";
      left.style.alignItems = "center";
      left.style.gap = "8px";
      left.innerHTML = `<span class="tier-badge${selected ? " is-selected" : ""}">${m.tier}</span><strong style="font-size:13px;">${m.name}</strong>`;

      const action = document.createElement("button");
      action.type = "button";
      action.className = `model-action-pill${m.id === "turbo" && m.state === "idle" ? " model-action-pill--dark" : ""}`;
      if (m.state === "idle") {
        action.textContent = "Download";
        action.onclick = () => startModelDownload(m);
      } else if (m.state === "downloading") {
        action.textContent = "Cancel";
        action.onclick = () => cancelModelDownload(m);
      } else {
        action.textContent = selected ? "Active" : "Installed";
        action.onclick = () => removeModel(m);
      }

      top.append(left, action);
      card.appendChild(top);

      const meta = document.createElement("p");
      meta.className = "model-meta";
      meta.textContent = m.summary;
      card.appendChild(meta);

      if (m.state === "downloading") {
        const track = document.createElement("div");
        track.className = "progress-track";
        const fill = document.createElement("div");
        fill.className = "progress-fill";
        fill.style.width = `${m.progress}%`;
        track.appendChild(fill);
        card.appendChild(track);
      }
      tierEl.appendChild(card);
    });

    const varEl = $("variationModelsList");
    varEl.innerHTML = "";
    MODELS.filter((m) => m.group === "var").forEach((m) => {
      const selected = state.activeModelId === m.id && m.state === "installed";
      const row = document.createElement("div");
      row.className = "var-row";
      const top = document.createElement("div");
      top.className = "p-row-between";
      const info = document.createElement("div");
      info.innerHTML = `<div style="font-size:13px;font-weight:600;color:${m.available ? "#0C0A09" : "#57534E"};">${m.name}</div><div class="model-meta" style="margin-top:1px;">${m.summary}</div>`;
      const btn = document.createElement("button");
      btn.type = "button";
      btn.className = "text-link-btn";
      btn.style.fontSize = "11px";
      if (!m.available) {
        btn.style.color = "#57534E";
        btn.textContent = "Unavailable";
        btn.onclick = () => startModelDownload(m);
      } else if (m.state === "downloading") {
        btn.textContent = `${m.progress}%`;
        btn.onclick = () => cancelModelDownload(m);
      } else if (m.state === "installed") {
        btn.textContent = selected ? "Active" : "Remove";
        btn.onclick = () => (selected ? removeModel(m) : (state.activeModelId = m.id, renderModels(), renderSyncedMeta()));
      } else {
        btn.textContent = "Get";
        btn.onclick = () => startModelDownload(m);
      }
      top.append(info, btn);
      row.appendChild(top);
      varEl.appendChild(row);
    });
  }

  function renderNotes() {
    const q = $("notesSearch").value.trim().toLowerCase();
    const list = $("notesList");
    list.innerHTML = "";
    const filtered = state.notes.filter((n) =>
      !q || n.title.toLowerCase().includes(q) || n.content.toLowerCase().includes(q)
    );
    if (!filtered.length) {
      const empty = document.createElement("div");
      empty.className = "p-card";
      empty.innerHTML = `<strong style="font-size:14px;">${q ? "No matching notes" : "No saved notes yet"}</strong><p class="p-sub" style="margin-top:4px;">Save a transcript from Live Dictation to see it here.</p>`;
      list.appendChild(empty);
      return;
    }

    filtered.forEach((n) => {
      const card = document.createElement("div");
      card.className = "p-card note-card";
      card.innerHTML = `<div class="p-row-between"><h3 class="note-card__title">${escapeHtml(n.title)}</h3><div style="display:flex;gap:2px;"><button class="text-link-btn" type="button" data-copy="${n.id}" aria-label="Copy note">Copy</button><button class="text-link-btn" type="button" data-del="${n.id}" aria-label="Delete note" style="color:#57534E;">Delete</button></div></div><p class="note-card__body">${escapeHtml(n.content)}</p><div class="note-card__meta">${n.time} · ${n.lang} · ${n.model}</div>`;

      card.querySelector("[data-copy]").onclick = (e) => {
        e.stopPropagation();
        navigator.clipboard?.writeText(n.content).catch(() => {});
        showToast("Copied note.");
      };
      card.querySelector("[data-del]").onclick = (e) => {
        e.stopPropagation();
        const wrap = document.createElement("div");
        wrap.innerHTML = `<p style="margin:0 0 10px;font-size:13px;color:#57534E;">Delete "${escapeHtml(n.title)}"?</p>`;
        const row = document.createElement("div");
        row.style.display = "flex";
        row.style.gap = "8px";
        const c = document.createElement("button");
        c.type = "button"; c.className = "p-btn p-btn--grow"; c.textContent = "Cancel"; c.onclick = closeModal;
        const d = document.createElement("button");
        d.type = "button"; d.className = "p-btn p-btn--grow"; d.style.background = "#DC2626"; d.style.color = "#FFFFFF"; d.textContent = "Delete";
        d.onclick = () => {
          state.notes = state.notes.filter((x) => x.id !== n.id);
          closeModal();
          renderNotes();
          showToast("Note deleted.");
        };
        row.append(c, d);
        wrap.appendChild(row);
        openModal("Delete note?", wrap);
      };
      card.onclick = () => {
        const wrap = document.createElement("div");
        wrap.style.display = "flex";
        wrap.style.flexDirection = "column";
        wrap.style.gap = "8px";
        const ti = document.createElement("input");
        ti.className = "p-input"; ti.value = n.title;
        const bo = document.createElement("textarea");
        bo.className = "p-input"; bo.style.height = "110px"; bo.style.padding = "10px"; bo.value = n.content;
        const sv = document.createElement("button");
        sv.type = "button"; sv.className = "p-btn p-btn--obsidian"; sv.textContent = "Save";
        sv.onclick = () => {
          if (!bo.value.trim()) return;
          n.title = ti.value.trim() || "Voice Note";
          n.content = bo.value.trim();
          closeModal();
          renderNotes();
        };
        wrap.append(ti, bo, sv);
        openModal("Edit Note", wrap);
      };
      list.appendChild(card);
    });
  }

  function escapeHtml(str) {
    return str.replace(/[&<>"']/g, (ch) => (
      { "&": "&amp;", "<": "&lt;", ">": "&gt;", '"': "&quot;", "'": "&#39;" }[ch]
    ));
  }

  // Event bindings
  document.querySelectorAll(".demo-pill[data-open-screen]").forEach((btn) => {
    btn.addEventListener("click", () => switchScreen(btn.dataset.openScreen));
  });
  document.querySelectorAll(".phone-nav-btn").forEach((btn) => {
    btn.addEventListener("click", () => switchScreen(btn.dataset.tab));
  });

  $("recordOrbBtn").addEventListener("click", () => toggleRecording(false));
  $("imeOrbBtn").addEventListener("click", () => toggleImeRecording(false));
  $("langQuickBtn").addEventListener("click", openLanguageModal);
  $("modelsLangPill").addEventListener("click", () => switchScreen("setup"));
  $("modelsEditBtn").addEventListener("click", () => switchScreen("setup"));
  $("viewMatchedBtn").addEventListener("click", () => switchScreen("models"));
  $("imeModelChip").addEventListener("click", () => switchScreen("models"));
  $("phoneModalClose").addEventListener("click", closeModal);
  $("phoneModalBackdrop").addEventListener("click", (e) => {
    if (e.target === $("phoneModalBackdrop")) closeModal();
  });

  $("copyTranscriptBtn").addEventListener("click", () => {
    const txt = `${state.committed} ${state.partial}`.trim();
    if (!txt) return;
    navigator.clipboard?.writeText(txt).catch(() => {});
    showToast("Copied transcript.");
  });

  $("clearTranscriptBtn").addEventListener("click", () => {
    state.committed = "";
    state.partial = "";
    renderTranscript();
  });

  $("saveNoteBtn").addEventListener("click", () => {
    const txt = state.committed.trim();
    if (!txt) return;
    const now = new Date();
    const hh = String(now.getHours()).padStart(2, "0");
    const mm = String(now.getMinutes()).padStart(2, "0");
    const info = langInfo(state.language);
    const model = activeModel();
    state.notes.unshift({
      id: state.nextNoteId++,
      title: txt.slice(0, 32).trim(),
      content: txt,
      lang: info.short,
      model: model ? model.name : "Whisper",
      time: `Today · ${hh}:${mm}`
    });
    renderNotes();
    showToast("Saved to Notes tab.");
  });

  $("importAudioBtn").addEventListener("click", () => {
    if (!activeModel()) {
      showToast("Download a model first.");
      return;
    }
    showToast("Decoded sample WAV locally.");
    state.committed = `${state.committed} Imported voice memo transcribed offline using ${activeModel().name}.`.trim();
    renderTranscript();
  });

  // IME keys
  $("imePunctToggle").addEventListener("click", () => {
    const strip = $("imePunctStrip");
    const nextHidden = !strip.hidden;
    strip.hidden = nextHidden;
    $("imePunctToggle").classList.toggle("is-on", !nextHidden);
  });

  $("imeToNumericBtn").addEventListener("click", () => {
    stopAllRecording();
    $("imeVoiceArea").hidden = true;
    $("imeNumericArea").hidden = false;
  });

  $("imeToVoiceBtn").addEventListener("click", () => {
    $("imeNumericArea").hidden = true;
    $("imeVoiceArea").hidden = false;
  });

  document.querySelector(".phone-ime").addEventListener("click", (e) => {
    const key = e.target.closest("[data-insert]");
    if (!key) return;
    const inp = $("composerInput");
    inp.value += key.dataset.insert;
    inp.focus();
  });

  const delAction = () => {
    const inp = $("composerInput");
    inp.value = inp.value.slice(0, -1);
  };
  $("imeDeleteBtn").addEventListener("click", delAction);
  $("imeDeleteBtnNum").addEventListener("click", delAction);
  $("imeDoneBtn").addEventListener("click", sendComposerMessage);
  $("imeDoneBtnNum").addEventListener("click", sendComposerMessage);
  $("composerForm").addEventListener("submit", (e) => {
    e.preventDefault();
    sendComposerMessage();
  });
  $("switchKeyboardBtn").addEventListener("click", () => showToast("System keyboard picker opened."));

  // Setup Benchmark
  $("rescanBtn").addEventListener("click", () => {
    $("rescanBtn").textContent = "Scanning…";
    $("rescanBtn").disabled = true;
    setTimeout(() => {
      const profiles = [
        { ram: 8, cpu: 8, speed: "High", tiers: 3 },
        { ram: 6, cpu: 8, speed: "High", tiers: 3 },
        { ram: 4, cpu: 6, speed: "Medium", tiers: 2 }
      ];
      const pick = profiles[Math.floor(Math.random() * profiles.length)];
      state.ramGb = pick.ram;
      state.cpuCores = pick.cpu;
      state.speed = pick.speed;
      state.matchedTiers = pick.tiers;
      $("benchSummary").textContent = `Measured on-device (${42 + Math.floor(Math.random() * 28)} ms compute pass).`;
      $("rescanBtn").textContent = "Re-scan";
      $("rescanBtn").disabled = false;
      renderSetup();
      showToast("Device benchmark updated.");
    }, 520);
  });

  $("setupAutoBtn").addEventListener("click", () => {
    state.language = "auto";
    renderSyncedMeta();
    renderSetup();
  });

  $("setupLangSearch").addEventListener("input", (e) => {
    const q = e.target.value.trim().toLowerCase();
    const res = $("setupLangResults");
    if (!q) {
      res.hidden = true;
      res.innerHTML = "";
      return;
    }
    const matches = LANGUAGES.filter((l) =>
      l.name.toLowerCase().includes(q) || l.code.toLowerCase() === q
    ).slice(0, 6);
    res.hidden = false;
    res.innerHTML = "";
    matches.forEach((m) => {
      const b = document.createElement("button");
      b.type = "button";
      b.className = "p-btn";
      b.style.width = "100%";
      b.style.justifyContent = "space-between";
      b.style.marginTop = "4px";
      b.innerHTML = `<span>${m.name}</span><span class="mono" style="font-size:10px;color:#57534E;">${m.short}</span>`;
      b.onclick = () => {
        state.language = m.code;
        $("setupLangSearch").value = "";
        res.hidden = true;
        renderSyncedMeta();
        renderSetup();
      };
      res.appendChild(b);
    });
  });

  $("notesSearch").addEventListener("input", renderNotes);

  // Initialize
  buildWaveform("recordWaveform", 28);
  buildWaveform("imeWaveform", 22);
  renderNumericKeypad();
  renderSyncedMeta();
  renderTranscript();
  renderSetup();
  renderModels();
  renderNotes();
})();
