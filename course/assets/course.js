// Khóa học Android — script dùng chung: mục lục + tìm bài + tiến độ, nút bài trước/sau, nút copy, tô màu code Kotlin.
// Mỗi trang bài học: <body data-root="../" data-lesson="0104">, có <nav id="sidebar"> và <div id="pager">.

const COURSE = [
  { part: "Phần 0 · Chuẩn bị", lessons: [
    { id: "0001", file: "p0/01-cai-dat.html", title: "Cài đặt môi trường" },
    { id: "0002", file: "p0/02-cau-truc-project.html", title: "Cấu trúc project & Gradle" },
    { id: "0003", file: "p0/03-logcat-debugger.html", title: "Logcat & Debugger" },
    { id: "0004", file: "p0/04-git.html", title: "Git cho lập trình viên Android" },
  ]},
  { part: "Phần 1 · Cơ bản", lessons: [
    { id: "0101", file: "p1/01-kotlin-co-ban.html", title: "Kotlin cơ bản" },
    { id: "0102", file: "p1/02-kotlin-ham-collection.html", title: "Kotlin: hàm, lambda, collection" },
    { id: "0103", file: "p1/03-activity-lifecycle.html", title: "Activity, Lifecycle, Resources" },
    { id: "0104", file: "p1/04-compose-layout.html", title: "Compose: Composable, Modifier, Layout" },
    { id: "0105", file: "p1/05-state.html", title: "State & State hoisting" },
    { id: "0106", file: "p1/06-material3-theme.html", title: "Material 3 & Theming" },
    { id: "0107", file: "p1/07-lazy-list.html", title: "Danh sách: LazyColumn & LazyGrid" },
    { id: "0108", file: "p1/08-navigation.html", title: "Navigation Compose" },
    { id: "0109", file: "p1/09-du-an-notes-1.html", title: "🛠 Dự án Notes (1): UI" },
    { id: "0110", file: "p1/10-du-an-notes-2.html", title: "🛠 Dự án Notes (2): Hoàn thiện" },
    { id: "0111", file: "p1/11-test-dau-tien.html", title: "Viết test đầu tiên" },
  ]},
  { part: "Phần 2 · Trung cấp", lessons: [
    { id: "0201", file: "p2/01-viewmodel-udf.html", title: "ViewModel & UDF" },
    { id: "0202", file: "p2/02-coroutines.html", title: "Coroutines" },
    { id: "0203", file: "p2/03-flow.html", title: "Flow & StateFlow" },
    { id: "0204", file: "p2/04-room.html", title: "Room: cơ sở dữ liệu" },
    { id: "0205", file: "p2/05-datastore.html", title: "DataStore" },
    { id: "0206", file: "p2/06-networking.html", title: "Gọi mạng: Retrofit, Coil" },
    { id: "0207", file: "p2/07-hilt.html", title: "Hilt: Dependency Injection" },
    { id: "0208", file: "p2/08-workmanager-notification.html", title: "WorkManager, Notification, Permission" },
    { id: "0209", file: "p2/09-du-an-tin-tuc-1.html", title: "🛠 Dự án Tin tức (1): Data & danh sách" },
    { id: "0210", file: "p2/10-du-an-tin-tuc-2.html", title: "🛠 Dự án Tin tức (2): UI & đồng bộ" },
  ]},
  { part: "Phần 3 · Nâng cao", lessons: [
    { id: "0301", file: "p3/01-clean-architecture.html", title: "Clean Architecture & multi-module" },
    { id: "0302", file: "p3/02-side-effects.html", title: "Compose: side-effects" },
    { id: "0303", file: "p3/03-animation-canvas.html", title: "Animation, Canvas, custom layout" },
    { id: "0304", file: "p3/04-paging.html", title: "Paging 3" },
    { id: "0305", file: "p3/05-testing.html", title: "Testing chuyên sâu" },
    { id: "0306", file: "p3/06-fragment-view-interop.html", title: "Fragment, View/XML & interop" },
    { id: "0307", file: "p3/07-performance.html", title: "Hiệu năng & Baseline Profile" },
    { id: "0308", file: "p3/08-security-r8.html", title: "Bảo mật & R8" },
    { id: "0309", file: "p3/09-ci-cd-release.html", title: "CI/CD & phát hành Google Play" },
  ]},
  { part: "Phần 4 · Chuyên sâu", lessons: [
    { id: "0401", file: "p4/01-compose-internals.html", title: "Compose internals" },
    { id: "0402", file: "p4/02-coroutines-internals.html", title: "Coroutines internals" },
    { id: "0403", file: "p4/03-process-death.html", title: "Process death & SavedState" },
    { id: "0404", file: "p4/04-memory-anr-perfetto.html", title: "Memory leak, ANR, Perfetto" },
    { id: "0405", file: "p4/05-adaptive-a11y.html", title: "Adaptive UI & Accessibility" },
    { id: "0406", file: "p4/06-kotlin-multiplatform.html", title: "Kotlin Multiplatform" },
    { id: "0407", file: "p4/07-capstone.html", title: "🛠 Capstone" },
  ]},
];

(function () {
  const body = document.body;
  const root = body.dataset.root || "";
  const current = body.dataset.lesson;
  const flat = COURSE.flatMap(p => p.lessons.filter(l => l.file));

  // Tiến độ: một bài "xong" khi mọi ô checklist cuối bài đã tick (lưu trong localStorage)
  const isDone = id => localStorage.getItem(`done-${id}`) === "1";
  const label = id => `${+id.slice(0, 2)}.${+id.slice(2)}`;   // "0103" -> "1.3"
  const fold = s => s.normalize("NFD").replace(/[\u0300-\u036f]/g, "").replace(/đ/gi, "d").toLowerCase();

  // Checklist: nhớ trạng thái trong localStorage; tick hết thì đánh dấu bài đã xong
  const boxes = [...document.querySelectorAll("ul.checklist input[type=checkbox]")];
  boxes.forEach((cb, i) => {
    const key = `ck-${current}-${i}`;
    cb.checked = localStorage.getItem(key) === "1";
    cb.onchange = () => {
      localStorage.setItem(key, cb.checked ? "1" : "0");
      if (current) localStorage.setItem(`done-${current}`, boxes.every(b => b.checked) ? "1" : "0");
      showProgress();
    };
  });
  if (current && boxes.length) localStorage.setItem(`done-${current}`, boxes.every(b => b.checked) ? "1" : "0");

  // Sidebar
  const nav = document.getElementById("sidebar");
  if (nav) {
    nav.setAttribute("aria-label", "Mục lục khóa học");
    let html = `<a class="brand" href="${root}index.html">📱 Android <span>A→Z</span></a>` +
      `<div class="progress" title="Bài xong = đã tick hết checklist cuối bài"><div class="bar"><span></span></div><small></small></div>` +
      `<details class="toc"><summary>Mục lục</summary>` +
      `<input type="search" class="filter" placeholder="Tìm bài…" aria-label="Tìm bài theo tên">`;
    for (const p of COURSE) {
      html += `<div class="part"><h4>${p.part}${p.soon ? " · sắp có" : ""}</h4>`;
      for (const l of p.lessons) {
        if (!l.file) { html += `<a class="item soon">${l.title}</a>`; continue; }
        const on = l.id === current;
        html += `<a class="item${on ? " active" : ""}" data-id="${l.id}" href="${root}${l.file}"${on ? ' aria-current="page"' : ""} data-key="${fold(label(l.id) + " " + l.title)}"><span class="no">${label(l.id)}</span>${l.title}</a>`;
      }
      html += `</div>`;
    }
    nav.innerHTML = html + `<p class="empty" hidden>Không có bài nào khớp.</p></details>`;
    showProgress();
    const toc = nav.querySelector(".toc");
    toc.open = !matchMedia("(max-width: 900px)").matches;   // điện thoại: mục lục gập lại để nội dung bài lên đầu
    const filter = nav.querySelector(".filter");
    filter.oninput = () => {
      const q = fold(filter.value.trim());
      let any = false;
      nav.querySelectorAll(".part").forEach(part => {
        let shown = 0;
        part.querySelectorAll("a.item[data-key]").forEach(a => {
          const hit = a.dataset.key.includes(q);
          a.hidden = !hit; shown += hit;
        });
        part.hidden = shown === 0; any ||= shown > 0;
      });
      nav.querySelector(".empty").hidden = any;
    };
  }

  function showProgress() {
    if (!nav) return;
    const done = flat.filter(l => isDone(l.id)).length;
    nav.querySelector(".progress .bar span").style.width = `${(100 * done / flat.length).toFixed(1)}%`;
    nav.querySelector(".progress small").textContent = `Đã xong ${done}/${flat.length} bài`;
    nav.querySelectorAll("a.item[data-id]").forEach(a => a.classList.toggle("done", isDone(a.dataset.id)));
  }

  // Link "bỏ qua mục lục" cho người dùng bàn phím / trình đọc màn hình
  const main = document.querySelector("main");
  if (main) {
    main.id ||= "content";
    body.insertAdjacentHTML("afterbegin", `<a class="skip" href="#${main.id}">Bỏ qua mục lục, tới nội dung</a>`);
  }

  // Pager
  const pager = document.getElementById("pager");
  if (pager && current) {
    const i = flat.findIndex(l => l.id === current);
    const prev = flat[i - 1], next = flat[i + 1];
    pager.innerHTML =
      (prev ? `<a href="${root}${prev.file}"><small>← Bài trước</small>${prev.title}</a>` : `<span style="flex:1"></span>`) +
      (next ? `<a class="next" href="${root}${next.file}"><small>Bài tiếp →</small>${next.title}</a>` : `<span style="flex:1"></span>`);
  }

  // Tô màu Kotlin / Gradle KTS (đơn giản, đủ dùng). Bỏ qua khối có class "no-hl".
  const KW = "package|import|class|interface|object|fun|val|var|return|if|else|when|for|while|do|in|is|as|null|true|false|this|super|private|public|internal|protected|override|open|abstract|data|sealed|enum|companion|const|lateinit|by|lazy|suspend|inline|try|catch|finally|throw|typealias|operator|infix|vararg|out|reified|it|init|constructor|break|continue";
  const re = new RegExp(
    String.raw`(\/\/[^\n]*|\/\*[\s\S]*?\*\/)` +            // 1 comment
    String.raw`|("""[\s\S]*?"""|"(?:\\.|[^"\\\n])*"|'(?:\\.|[^'\\])')` + // 2 string
    String.raw`|(@[A-Za-z_]\w*)` +                          // 3 annotation
    String.raw`|\b(${KW})\b` +                              // 4 keyword
    String.raw`|\b(\d[\d_]*(?:\.\d+)?[fFLdD]?|0x[0-9a-fA-F]+)\b` + // 5 number
    String.raw`|\b([A-Z][A-Za-z0-9_]*)\b`,                  // 6 Type
    "g");
  const esc = s => s.replace(/&/g, "&amp;").replace(/</g, "&lt;").replace(/>/g, "&gt;");
  function highlight(src) {
    let out = "", last = 0;
    src.replace(re, (m, c, s, a, k, n, t, off) => {
      out += esc(src.slice(last, off));
      const cls = c ? "c" : s ? "s" : a ? "a" : k ? "k" : n ? "n" : "t";
      out += `<span class="tok-${cls}">${esc(m)}</span>`;
      last = off + m.length;
    });
    return out + esc(src.slice(last));
  }

  document.querySelectorAll(".code").forEach(box => {
    const code = box.querySelector("pre code");
    if (!code) return;
    const raw = code.textContent.replace(/^\n/, "").replace(/\s+$/, "");
    if (!box.classList.contains("terminal") && !code.classList.contains("no-hl")) {
      code.innerHTML = highlight(raw);
    } else {
      code.textContent = raw;
    }
    const btn = document.createElement("button");
    btn.className = "copy"; btn.type = "button"; btn.textContent = "Copy"; btn.setAttribute("aria-live", "polite");
    btn.onclick = () => navigator.clipboard.writeText(raw).then(() => {
      btn.textContent = "Đã copy ✓"; setTimeout(() => (btn.textContent = "Copy"), 1500);
    });
    box.appendChild(btn);
  });

})();
