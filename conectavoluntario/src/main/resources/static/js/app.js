/* ConectaVoluntário — integração do frontend com a API Spring Boot (dados salvos em dados/*.txt). */
(() => {
  const API = "/api";
  const $ = (s, r = document) => r.querySelector(s);
  const $$ = (s, r = document) => [...r.querySelectorAll(s)];
  const token = () => localStorage.getItem("cv_token") || "";
  const esc = v => String(v ?? "").replace(/[&<>"']/g, c => ({"&":"&amp;","<":"&lt;",">":"&gt;",'"':"&quot;","'":"&#39;"}[c]));
  const fmt = d => { const m = /^(\d{4})-(\d{2})-(\d{2})/.exec(d || ""); return m ? `${m[3]}/${m[2]}/${m[1]}` : ""; };
  const hoje = () => new Date().toISOString().slice(0, 10);
  const passou = d => !!d && d < hoje();
  const val = id => document.getElementById(id)?.value?.trim() || "";
  const num = (k, n) => $$(`[data-cv="${k}"]`).forEach(e => e.textContent = n);
  const txt = (k, t) => $$(`[data-cv="${k}"]`).forEach(e => e.textContent = t ?? "");
  const lista = k => $(`[data-cv-list="${k}"]`);
  const alertError = e => window.alert(e.message || "Erro de comunicação com o servidor.");

  async function request(path, options = {}) {
    const hasBody = options.body !== undefined;
    const res = await fetch(API + path, { ...options, headers: {
      ...(hasBody ? {"Content-Type":"application/json"} : {}),
      ...(token() ? {"Authorization":"Bearer " + token()} : {}), ...(options.headers || {}) } });
    const body = await res.json().catch(() => ({}));
    if (!res.ok) { const e = new Error(body.erro || "Não foi possível concluir a operação."); e.status = res.status; throw e; }
    return body;
  }
  const send = (m, path, data) => request(path, { method: m, body: JSON.stringify(data) });
  const home = tipo => tipo === "ong" ? "/ong/PainelOng.html" : "/voluntario/DashboardVoluntario.html";

  // ---------- modelos de HTML (mesmas classes do Stitch)
  const BADGE = {
    PENDENTE: ["bg-warning-container text-on-warning-container", "Em análise"],
    APROVADA: ["bg-success-container text-on-success-container", "Aprovada"],
    RECUSADA: ["bg-error-container text-on-error-container", "Recusada"]
  };
  const badge = st => { const [c, t] = BADGE[st] || BADGE.PENDENTE;
    return `<span role="status" class="inline-flex items-center px-3 py-1 rounded-full ${c} font-body text-label-md whitespace-nowrap"><span data-design-text-token="label-md">${t}</span></span>`; };
  const vazio = (msg, link) => `<div class="col-span-full bg-surface-container-low border border-outline-variant rounded-md p-6 text-center font-body text-body-md text-on-surface-variant w-full">${esc(msg)}${link ? ` <a href="${link[0]}" class="text-primary hover:underline">${esc(link[1])}</a>` : ""}</div>`;
  const detalheUrl = id => `/oportunidades/DetalhesOportunidade.html?id=${id}`;
  const vagaCard = v => `<article data-component-id="card-action" data-component-type="card" data-component-variant="action" class="h-full bg-surface-container-lowest border border-outline-variant rounded-lg overflow-hidden flex flex-col justify-between">
    <div class="p-5 flex flex-col gap-3">
      <div class="flex items-center justify-between gap-2">
        <span class="font-body text-label-md text-primary" data-design-text-token="label-md">${esc(v.categoria || "Geral")}</span>
        <span class="px-2.5 py-0.5 rounded-full bg-primary-container text-on-primary-container font-body text-label-md" data-design-text-token="label-md">${v.vagasDisponiveis} ${v.vagasDisponiveis === 1 ? "vaga" : "vagas"}</span>
      </div>
      <h3 class="font-headline text-title-lg text-on-surface" data-design-text-token="title-lg">${esc(v.tituloVaga)}</h3>
      <p class="font-body text-body-md text-on-surface-variant text-pretty line-clamp-3" data-design-text-token="body-md">${esc(v.descricao)}</p>
      <p class="font-body text-label-md text-on-surface-variant" data-design-text-token="label-md">${esc(v.nomeInstituicao)} • ${esc(v.local)}</p>
    </div>
    <footer class="px-5 py-4 border-t border-outline-variant flex items-center justify-between gap-3">
      <span class="font-mono text-mono-md text-on-surface-variant tabular-nums" data-design-text-token="mono-md">${fmt(v.dataEvento)}</span>
      <a href="${detalheUrl(v.idVaga)}" class="px-4 py-2 rounded bg-primary text-on-primary font-body text-label-lg hover:bg-success transition-colors duration-state-change"><span data-design-text-token="label-lg">Inscrever-se</span></a>
    </footer></article>`;
  const linhaVaga = v => `<div class="py-3.5 flex flex-col sm:flex-row sm:items-center justify-between gap-2"><div>
    <h3 class="font-body text-label-lg text-on-surface" data-design-text-token="label-lg">${esc(v.tituloVaga)}</h3>
    <p class="font-body text-body-md text-on-surface-variant" data-design-text-token="body-md">${esc(v.nomeInstituicao)} • ${esc(v.local)} • ${fmt(v.dataEvento)}</p></div>
    <a href="${detalheUrl(v.idVaga)}" class="font-body text-label-lg text-primary hover:underline shrink-0"><span data-design-text-token="label-lg">Ver vaga</span></a></div>`;
  const inscCard = (c, hist) => `<article class="bg-surface-container-lowest border border-outline-variant rounded-lg p-6 flex flex-col md:flex-row md:items-center justify-between gap-5">
    <div class="flex flex-col gap-2"><div class="flex flex-wrap items-center gap-3">${badge(c.statusCandidatura)}
      <span class="font-mono text-mono-md text-on-surface-variant tabular-nums" data-design-text-token="mono-md">Inscrito em ${fmt(c.dataCandidatura)}</span></div>
      <h2 class="font-headline text-title-lg text-on-surface" data-design-text-token="title-lg">${esc(c.tituloVaga)}</h2>
      <p class="font-body text-body-md text-on-surface-variant" data-design-text-token="body-md">${esc(c.nomeInstituicao)} • ${esc(c.local)} • ${hist ? "Realizada" : "Data"}: ${fmt(c.dataEvento)}</p></div>
    <div class="flex flex-wrap items-center gap-3 shrink-0"><a href="${detalheUrl(c.idVaga)}" class="px-4 py-2 rounded bg-primary text-on-primary font-body text-label-lg hover:bg-success transition-colors duration-state-change"><span data-design-text-token="label-lg">Ver detalhes</span></a></div></article>`;
  const ICONES = {"Saúde":"health_and_safety","Educação":"school","Meio Ambiente":"eco","Animais":"pets","Assistência Social":"volunteer_activism","Cultura e Esporte":"sports_soccer"};

  const iniciais = n => (n || "?").trim().split(/\s+/).slice(0, 2).map(p => p[0]).join("").toUpperCase();

  // ---------- autenticação
  function sair(e) {
    e.preventDefault();
    request("/auth/logout", { method: "POST" }).catch(() => {}).finally(() => {
      localStorage.removeItem("cv_token"); localStorage.removeItem("cv_usuario"); location.href = "/auth/Login.html"; });
  }
  async function guarda() {
    const role = document.body.dataset.cvRole;
    if (!role) return null;
    let me;
    try { me = await request("/auth/me"); }
    catch (e) {
      localStorage.removeItem("cv_token");
      if (e.status === 401 || !token()) { sessionStorage.setItem("cv_next", location.pathname + location.search); location.href = "/auth/Login.html"; }
      else alertError(e);
      return null;
    }
    if (me.tipo !== role) { location.href = home(me.tipo); return null; }
    $$("[data-cv-logout]").forEach(a => a.addEventListener("click", sair));
    txt("nome", me.nome); txt("primeiro-nome", (me.nome || "").split(" ")[0]);
    txt("iniciais", iniciais(me.nome)); txt("ong-nome", me.nome); txt("ong-cnpj", me.cnpj ? "CNPJ " + me.cnpj : "");
    return me;
  }

  // ---------- telas públicas e de autenticação
  function login() {
    const form = $("#login-form"); if (!form) return;
    let perfil = "voluntario";
    $("#btn-perfil-voluntario")?.addEventListener("click", () => perfil = "voluntario");
    $("#btn-perfil-ong")?.addEventListener("click", () => perfil = "ong");
    form.addEventListener("submit", async e => {
      e.preventDefault();
      try {
        const d = await send("POST", "/auth/login", { tipo: perfil, email: val("email"), senha: $("#senha").value });
        localStorage.setItem("cv_token", d.token); localStorage.setItem("cv_usuario", JSON.stringify({ id: d.id, tipo: d.tipo, nome: d.nome }));
        const next = sessionStorage.getItem("cv_next"); sessionStorage.removeItem("cv_next");
        const ok = next && next.startsWith(d.tipo === "ong" ? "/ong/" : "/voluntario/") || next && d.tipo !== "ong" && next.startsWith("/oportunidades/");
        location.href = ok ? next : home(d.tipo);
      } catch (err) { alertError(err); }
    });
  }
  function cadastros() {
    $("#vol-form")?.addEventListener("submit", async e => {
      e.preventDefault();
      try {
        await send("POST", "/auth/cadastro/voluntario", { nome: val("nome"), cpf: val("cpf"), dataNascimento: val("nascimento"), email: val("email-vol"),
          senha: $("#senha-vol").value, cidade: val("cidade"), disponibilidade: val("disponibilidade"), habilidades: val("habilidades"), telefone: val("telefone-vol") });
        alert("Cadastro realizado! Agora entre com seu e-mail e senha."); location.href = "/auth/Login.html";
      } catch (err) { alertError(err); }
    });
    $("#ong-form")?.addEventListener("submit", async e => {
      e.preventDefault();
      try {
        await send("POST", "/auth/cadastro/ong", { razaoSocial: val("nome-ong"), cnpj: val("cnpj"), causaPrincipal: val("area-ong"), responsavel: val("responsavel"),
          cidade: val("cidade-ong"), descricao: val("descricao-ong"), email: val("email-ong"), senha: $("#senha-ong").value });
        alert("Cadastro da ONG realizado! Agora entre com seu e-mail e senha."); location.href = "/auth/Login.html";
      } catch (err) { alertError(err); }
    });
  }
  async function index() {
    const el = lista("index-vagas"); if (!el) return;
    try { const vs = (await request("/oportunidades")).sort((a, b) => b.idVaga - a.idVaga).slice(0, 3);
      el.innerHTML = vs.length ? vs.map(vagaCard).join("") : vazio("Nenhuma oportunidade publicada ainda."); }
    catch (e) { el.innerHTML = vazio("Não foi possível carregar as oportunidades."); }
  }

  // ---------- voluntário
  async function dashboard() {
    const [vs, cs] = await Promise.all([request("/oportunidades"), request("/candidaturas/minhas")]);
    const ap = cs.filter(c => c.statusCandidatura === "APROVADA");
    num("cnt-pendente", cs.filter(c => c.statusCandidatura === "PENDENTE").length); num("cnt-aprovada", ap.length);
    num("cnt-participadas", ap.filter(c => passou(c.dataEvento)).length);
    const ativas = cs.filter(c => c.statusCandidatura !== "RECUSADA").sort((a, b) => b.idCandidatura - a.idCandidatura).slice(0, 3);
    lista("insc-resumo").innerHTML = ativas.length ? ativas.map(c => `<div class="flex items-center justify-between gap-3"><div class="min-w-0">
      <p class="font-body text-label-lg text-on-surface" data-design-text-token="label-lg">${esc(c.tituloVaga)}</p>
      <p class="font-body text-label-md text-on-surface-variant" data-design-text-token="label-md">${esc(c.nomeInstituicao)} • ${esc(c.local)}</p></div>${badge(c.statusCandidatura)}</div>`).join("")
      : `<p class="font-body text-body-md text-on-surface-variant">Você ainda não se inscreveu em nenhuma oportunidade.</p>`;
    const prox = ap.filter(c => !passou(c.dataEvento)).sort((a, b) => a.dataEvento.localeCompare(b.dataEvento))[0];
    $('[data-cv="proxima"]').innerHTML = prox ? `<div class="flex items-start justify-between gap-4"><div class="flex flex-col gap-1">
      <span class="inline-flex items-center gap-1.5 font-body text-label-md text-on-primary-container"><span class="material-symbols-outlined text-title-md" aria-hidden="true">event_available</span><span data-design-text-token="label-md">Participação confirmada • Próxima ação</span></span>
      <h2 class="font-headline text-headline-md text-on-primary-container" data-design-text-token="headline-md">${esc(prox.tituloVaga)}</h2>
      <p class="font-body text-body-md text-on-primary-container" data-design-text-token="body-md">Organizada por ${esc(prox.nomeInstituicao)}</p></div>${badge("APROVADA")}</div>
      <div class="grid grid-cols-1 sm:grid-cols-2 gap-4 bg-surface-container-lowest rounded-md p-4">
      <div class="flex items-center gap-2.5"><span class="material-symbols-outlined text-title-lg text-primary" aria-hidden="true">calendar_today</span><div><p class="font-body text-label-md text-on-surface-variant">Data</p><p class="font-mono text-mono-md text-on-surface tabular-nums">${fmt(prox.dataEvento)}</p></div></div>
      <div class="flex items-center gap-2.5"><span class="material-symbols-outlined text-title-lg text-primary" aria-hidden="true">location_on</span><div><p class="font-body text-label-md text-on-surface-variant">Local</p><p class="font-body text-body-md text-on-surface">${esc(prox.local)}</p></div></div></div>
      <a href="${detalheUrl(prox.idVaga)}" class="font-body text-label-lg text-on-primary-container hover:underline">Ver detalhes</a>`
      : `<div class="flex flex-col gap-2"><h2 class="font-headline text-headline-md text-on-primary-container">Nenhuma participação confirmada</h2>
      <p class="font-body text-body-md text-on-primary-container">Quando uma ONG aprovar sua inscrição, a próxima atividade aparecerá aqui.</p></div>`;
    const cats = {}; vs.forEach(v => { const k = v.categoria || "Geral"; cats[k] = (cats[k] || 0) + 1; });
    const ce = Object.entries(cats).sort((a, b) => b[1] - a[1]).slice(0, 4);
    lista("categorias").innerHTML = ce.length ? ce.map(([k, n]) => `<a href="/voluntario/ExplorarOportunidades.html?categoria=${encodeURIComponent(k)}" data-component-id="card-interactive" data-component-type="card" data-component-variant="interactive" class="h-full bg-surface-container-lowest border border-outline-variant rounded-lg p-5 flex items-center gap-4 hover:bg-surface-container-low hover:border-primary transition-colors duration-state-change">
      <span class="w-11 h-11 rounded-md bg-primary-container text-on-primary-container flex items-center justify-center shrink-0"><span class="material-symbols-outlined text-title-lg" aria-hidden="true">${ICONES[k] || "category"}</span></span>
      <div><h3 class="font-headline text-title-md text-on-surface" data-design-text-token="title-md">${esc(k)}</h3><p class="font-body text-body-md text-on-surface-variant" data-design-text-token="body-md">${n} ${n === 1 ? "ação aberta" : "ações abertas"}</p></div></a>`).join("")
      : vazio("Ainda não há categorias com ações abertas.");
    const feitas = new Set(cs.map(c => c.idVaga));
    const rec = vs.filter(v => !feitas.has(v.idVaga) && v.vagasDisponiveis > 0).slice(0, 3);
    lista("recomendadas").innerHTML = rec.length ? rec.map(vagaCard).join("") : vazio("Nenhuma oportunidade disponível no momento.");
    const rc = [...vs].sort((a, b) => b.idVaga - a.idVaga).slice(0, 3);
    lista("recentes").innerHTML = rc.length ? rc.map(linhaVaga).join("") : `<p class="py-3.5 font-body text-body-md text-on-surface-variant">Nenhuma oportunidade publicada ainda.</p>`;
    const h = ap.filter(c => passou(c.dataEvento));
    lista("historico").innerHTML = h.length ? h.map(c => `<div class="bg-surface-container-low rounded-md p-4 flex items-center justify-between gap-3"><div>
      <p class="font-body text-label-lg text-on-surface" data-design-text-token="label-lg">${esc(c.tituloVaga)}</p>
      <p class="font-body text-label-md text-on-surface-variant" data-design-text-token="label-md">Concluída em ${fmt(c.dataEvento)}</p></div></div>`).join("")
      : `<p class="font-body text-body-md text-on-surface-variant">Você ainda não concluiu nenhuma participação.</p>`;
  }
  async function inscricoes() {
    const cs = (await request("/candidaturas/minhas")).sort((a, b) => b.idCandidatura - a.idCandidatura);
    const hist = c => c.statusCandidatura === "RECUSADA" || passou(c.dataEvento);
    const a = cs.filter(c => !hist(c)), h = cs.filter(hist);
    txt("tab-ativas", `Inscrições ativas (${a.length})`); txt("tab-historico", `Histórico (${h.length})`);
    lista("insc-ativas").innerHTML = a.length ? a.map(c => inscCard(c, false)).join("") : vazio("Você não tem inscrições ativas.", ["/voluntario/ExplorarOportunidades.html", "Explorar oportunidades"]);
    lista("insc-historico").innerHTML = h.length ? h.map(c => inscCard(c, true)).join("") : vazio("Seu histórico está vazio.");
  }
  async function explorar() {
    const sel = $("#filtro-causa"), cid = $("#filtro-cidade"), busca = $("#busca-acao"), el = lista("oportunidades");
    const todas = sel.options[0].textContent;
    sel.innerHTML = `<option value="">${esc(todas)}</option>` + Object.keys(ICONES).map(k => `<option value="${k}">${k}</option>`).join("");
    const pre = new URLSearchParams(location.search).get("categoria"); if (pre) sel.value = pre;
    const carregar = async () => {
      const p = new URLSearchParams();
      if (busca.value.trim()) p.set("busca", busca.value.trim());
      if (sel.value) p.set("categoria", sel.value);
      if (cid.selectedIndex > 0) p.set("cidade", cid.value.split(" ")[0]);
      try { const vs = await request("/oportunidades?" + p);
        el.innerHTML = vs.length ? vs.map(vagaCard).join("") : vazio("Nenhuma oportunidade encontrada."); }
      catch (e) { el.innerHTML = vazio(e.message); }
    };
    ["input", "change"].forEach(ev => [busca, sel, cid].forEach(x => x.addEventListener(ev, carregar)));
    carregar();
  }
  async function detalhe() {
    const id = new URLSearchParams(location.search).get("id"), btn = $("#apply-btn");
    const falha = m => { txt("d-titulo", m); btn.disabled = true; btn.classList.add("hidden"); };
    if (!id) return falha("Oportunidade não encontrada.");
    try {
      const [v, cs] = await Promise.all([request("/oportunidades/" + id), request("/candidaturas/minhas")]);
      txt("d-categoria", v.categoria || "Geral"); txt("d-status", v.status === "ABERTA" ? "Aberta" : "Encerrada"); txt("d-titulo", v.tituloVaga);
      txt("d-ong", v.nomeInstituicao); txt("d-local", v.local); txt("d-data", fmt(v.dataEvento));
      txt("d-vagas", `${v.vagasDisponiveis} ${v.vagasDisponiveis === 1 ? "vaga" : "vagas"}`);
      txt("d-descricao", v.descricao); txt("d-habilidades", v.habilidadesRequeridas || "Não informadas.");
      const jaInscrito = cs.some(c => c.idVaga === v.idVaga);
      if (jaInscrito || v.status !== "ABERTA" || v.vagasDisponiveis < 1 || passou(v.dataEvento)) bloquear(jaInscrito ? "Candidatura enviada" : "Inscrições indisponíveis");
    } catch (e) { falha(e.message); }
  }
  function bloquear(t) {
    const b = $("#apply-btn"); b.disabled = true;
    b.className = "inline-flex items-center justify-center gap-2 px-6 py-3 rounded bg-surface-container-high text-on-surface-variant font-body text-label-lg cursor-not-allowed";
    b.innerHTML = `<span class="material-symbols-outlined text-title-md" aria-hidden="true">check</span><span>${esc(t)}</span>`;
  }
  window.handleApply = async () => {
    try {
      await send("POST", "/candidaturas", { idVaga: Number(new URLSearchParams(location.search).get("id")) });
      $("#apply-confirmation")?.classList.remove("hidden"); bloquear("Candidatura enviada"); window.scrollTo({ top: 0, behavior: "smooth" });
    } catch (e) { alertError(e); }
  };
  async function perfil(me) {
    const campos = { nome: me.nome, cpf: me.cpf, nascimento: me.dataNascimento, email: me.email, telefone: me.telefone, cidade: me.cidade, disponibilidade: me.disponibilidade, habilidades: me.habilidades };
    Object.entries(campos).forEach(([k, v]) => { const i = $("#perfil-" + k); if (i) i.value = v || ""; });
    txt("perfil-subtitulo", me.cidade ? `Voluntário(a) em ${me.cidade}` : "Voluntário(a)");
    const orig = window.toggleEdit;
    window.toggleEdit = ed => { orig(ed); ["perfil-cpf", "perfil-email"].forEach(i => $("#" + i).disabled = true); };
    window.saveProfile = async () => {
      try {
        const n = await send("PUT", "/auth/me", { nome: val("perfil-nome"), dataNascimento: val("perfil-nascimento"), telefone: val("perfil-telefone"),
          cidade: val("perfil-cidade"), disponibilidade: val("perfil-disponibilidade"), habilidades: val("perfil-habilidades") });
        txt("nome", n.nome); txt("primeiro-nome", n.nome.split(" ")[0]); txt("iniciais", iniciais(n.nome));
        txt("perfil-subtitulo", n.cidade ? `Voluntário(a) em ${n.cidade}` : "Voluntário(a)");
        window.toggleEdit(false); $("#save-alert")?.classList.remove("hidden");
      } catch (e) { alertError(e); }
    };
    const cs = (await request("/candidaturas/minhas")).sort((a, b) => b.idCandidatura - a.idCandidatura);
    lista("perfil-candidaturas").innerHTML = cs.length ? cs.map(c => `<div class="py-4 flex flex-col sm:flex-row sm:items-center justify-between gap-3"><div>
      <h3 class="font-headline text-title-md text-on-surface">${esc(c.tituloVaga)}</h3>
      <p class="font-body text-body-md text-on-surface-variant tabular-nums">${esc(c.nomeInstituicao)} • ${fmt(c.dataEvento)} • ${esc(c.local)}</p></div>
      <span class="self-start sm:self-center">${badge(c.statusCandidatura)}</span></div>`).join("")
      : `<p class="py-4 font-body text-body-md text-on-surface-variant">Você ainda não se candidatou a nenhuma oportunidade.</p>`;
  }

  // ---------- ONG
  const decidir = async (id, status) => { try { await send("PATCH", `/candidaturas/${id}/status`, { status }); return true; } catch (e) { alertError(e); return false; } };
  const botoes = c => c.statusCandidatura === "PENDENTE" ? `<div class="inline-flex items-center gap-2">
    <button type="button" data-decidir="${c.idCandidatura}" data-status="APROVADA" class="px-3 py-1.5 rounded bg-primary text-on-primary font-body text-label-md hover:bg-success transition-colors duration-state-change"><span data-design-text-token="label-md">Aprovar</span></button>
    <button type="button" data-decidir="${c.idCandidatura}" data-status="RECUSADA" class="px-3 py-1.5 rounded bg-surface-container-lowest border border-outline-variant text-on-surface-variant font-body text-label-md hover:bg-error-container hover:text-on-error-container transition-colors duration-state-change"><span data-design-text-token="label-md">Recusar</span></button></div>`
    : `<span class="font-body text-label-md text-on-surface-variant">${c.statusCandidatura === "APROVADA" ? "Aprovada" : "Recusada"}</span>`;
  function ligarDecisoes(recarregar) {
    document.addEventListener("click", async e => {
      const b = e.target.closest("[data-decidir]"); if (!b) return;
      b.disabled = true; if (await decidir(b.dataset.decidir, b.dataset.status)) recarregar(); else b.disabled = false;
    });
  }
  async function painel() {
    const carregar = async () => {
      const [vs, cs] = await Promise.all([request("/oportunidades/minhas"), request("/instituicoes/candidaturas")]);
      const pend = cs.filter(c => c.statusCandidatura === "PENDENTE").sort((a, b) => b.idCandidatura - a.idCandidatura);
      const ativas = vs.filter(v => v.status === "ABERTA" && !passou(v.dataEvento));
      num("kpi-publicadas", vs.length); num("kpi-ativas", ativas.length); num("kpi-pendentes", pend.length);
      num("kpi-voluntarios", new Set(cs.filter(c => c.statusCandidatura === "APROVADA").map(c => c.idVoluntario)).size);
      num("badge-pendentes", pend.length); txt("gerenciar-todas", `Gerenciar todas (${cs.length})`);
      const td = "px-5 py-4 font-body text-body-md text-on-surface-variant";
      lista("painel-fila").innerHTML = pend.length ? pend.slice(0, 5).map(c => `<tr class="hover:bg-surface-container-low transition-colors duration-state-change">
        <td class="px-5 py-4 font-body text-label-lg text-on-surface">${esc(c.nomeVoluntario)}</td><td class="${td}">${esc(c.tituloVaga)}</td>
        <td class="px-5 py-4 font-mono text-mono-md text-on-surface-variant tabular-nums">${fmt(c.dataCandidatura)}</td><td class="px-5 py-4 text-right">${botoes(c)}</td></tr>`).join("")
        : `<tr><td colspan="4" class="px-5 py-6 text-center ${td}">Nenhuma inscrição aguardando aprovação.</td></tr>`;
      lista("painel-ativas").innerHTML = ativas.length ? ativas.map(v => `<div class="py-3.5 flex items-center justify-between gap-4"><div>
        <h3 class="font-body text-label-lg text-on-surface" data-design-text-token="label-lg">${esc(v.tituloVaga)}</h3>
        <p class="font-body text-body-md text-on-surface-variant" data-design-text-token="body-md">${fmt(v.dataEvento)} • ${v.vagasPreenchidas} de ${v.vagasLimite} vagas preenchidas</p></div>
        <span class="px-3 py-1 rounded-full bg-success-container text-on-success-container font-body text-label-md shrink-0" data-design-text-token="label-md">Ativa</span></div>`).join("")
        : `<p class="py-3.5 font-body text-body-md text-on-surface-variant">Nenhuma oportunidade ativa. Publique a primeira oportunidade.</p>`;
      const rec = [...cs].sort((a, b) => b.idCandidatura - a.idCandidatura).slice(0, 4);
      lista("painel-atividades").innerHTML = rec.length ? rec.map(c => `<li class="flex items-center gap-3"><span class="w-2.5 h-2.5 rounded-full bg-primary shrink-0" aria-hidden="true"></span><div>
        <p class="font-body text-body-md text-on-surface" data-design-text-token="body-md"><strong>${esc(c.nomeVoluntario)}</strong> se inscreveu em ${esc(c.tituloVaga)}.</p>
        <p class="font-body text-label-md text-on-surface-variant" data-design-text-token="label-md">${fmt(c.dataCandidatura)}</p></div></li>`).join("")
        : `<li class="font-body text-body-md text-on-surface-variant">Nenhuma atividade registrada ainda.</li>`;
    };
    ligarDecisoes(carregar); await carregar();
  }
  function perfilOng(me) {
    const resumo = o => txt("ong-resumo", [o.nome, o.causaPrincipal && "Área: " + o.causaPrincipal, o.cidade, o.email].filter(Boolean).join(" • "));
    resumo(me);
    const campo = (id, rot, v, tipo = "text") => `<label class="flex flex-col gap-1.5"><span class="font-body text-label-lg text-on-surface">${rot}</span>${tipo === "area"
      ? `<textarea id="${id}" rows="3" class="w-full rounded border border-outline-variant bg-surface-container-lowest px-3.5 py-2 font-body text-body-md text-on-surface">${esc(v)}</textarea>`
      : `<input id="${id}" type="text" value="${esc(v)}" class="w-full rounded border border-outline-variant bg-surface-container-lowest px-3.5 py-2 font-body text-body-md text-on-surface">`}</label>`;
    document.body.insertAdjacentHTML("beforeend", `<div id="ong-modal" class="hidden fixed inset-0 z-50 bg-on-surface/40 flex items-center justify-center p-4"><div class="bg-surface-container-lowest border border-outline-variant rounded-lg max-w-lg w-full p-6 flex flex-col gap-4 max-h-[90vh] overflow-y-auto">
      <h3 class="font-headline text-headline-md text-on-surface">Editar perfil da ONG</h3>
      ${campo("ong-e-nome", "Nome da instituição", me.nome)}${campo("ong-e-causa", "Área de atuação", me.causaPrincipal)}${campo("ong-e-cidade", "Cidade", me.cidade)}
      ${campo("ong-e-resp", "Responsável", me.responsavel)}${campo("ong-e-tel", "Telefone", me.telefone)}${campo("ong-e-desc", "Descrição", me.descricao, "area")}
      <div class="pt-2 flex justify-end gap-3"><button type="button" id="ong-cancelar" class="px-4 py-2 rounded text-on-surface-variant font-body text-label-lg hover:bg-surface-container-low">Cancelar</button>
      <button type="button" id="ong-salvar" class="px-5 py-2 rounded bg-primary text-on-primary font-body text-label-lg hover:bg-success">Salvar alterações</button></div></div></div>`);
    const m = $("#ong-modal");
    $("[data-cv-edit-ong]")?.addEventListener("click", e => { e.preventDefault(); m.classList.remove("hidden"); });
    $("#ong-cancelar").onclick = () => m.classList.add("hidden");
    $("#ong-salvar").onclick = async () => {
      try {
        const n = await send("PUT", "/auth/me", { razaoSocial: val("ong-e-nome"), causaPrincipal: val("ong-e-causa"), cidade: val("ong-e-cidade"),
          responsavel: val("ong-e-resp"), telefone: val("ong-e-tel"), descricao: val("ong-e-desc") });
        txt("ong-nome", n.nome); resumo(n); m.classList.add("hidden");
      } catch (e) { alertError(e); }
    };
  }
  async function gerenciar() {
    let cs = [], filtro = "todas";
    const ok = c => filtro === "todas" || (filtro === "pendente" && c.statusCandidatura === "PENDENTE") || (filtro === "aprovada" && c.statusCandidatura === "APROVADA" && !passou(c.dataEvento))
      || (filtro === "concluida" && c.statusCandidatura === "APROVADA" && passou(c.dataEvento));
    const desenhar = () => {
      const q = val("busca-voluntario").toLowerCase();
      const v = cs.filter(ok).filter(c => (c.nomeVoluntario + " " + c.tituloVaga).toLowerCase().includes(q));
      lista("gerenciar").innerHTML = v.length ? v.map(c => `<tr class="hover:bg-surface-container-low transition-colors duration-state-change">
        <td class="px-5 py-4"><p class="font-body text-label-lg text-on-surface">${esc(c.nomeVoluntario)}</p><p class="font-body text-label-md text-on-surface-variant">${esc(c.emailVoluntario)}${c.telefoneVoluntario ? " • " + esc(c.telefoneVoluntario) : ""}</p></td>
        <td class="px-5 py-4 font-body text-body-md text-on-surface-variant">${esc(c.tituloVaga)}</td>
        <td class="px-5 py-4 font-mono text-mono-md text-on-surface-variant tabular-nums">${fmt(c.dataCandidatura)}</td>
        <td class="px-5 py-4">${badge(c.statusCandidatura)}</td><td class="px-5 py-4 text-right">${botoes(c)}</td></tr>`).join("")
        : `<tr><td colspan="5" class="px-5 py-6 text-center font-body text-body-md text-on-surface-variant">Nenhuma inscrição encontrada.</td></tr>`;
    };
    const carregar = async () => {
      cs = (await request("/instituicoes/candidaturas")).sort((a, b) => b.idCandidatura - a.idCandidatura);
      const f = k => { const s = filtro; filtro = k; const n = cs.filter(ok).length; filtro = s; return n; };
      txt("f-todas", `Todas (${f("todas")})`); txt("f-pendente", `Aguardando aprovação (${f("pendente")})`);
      txt("f-aprovada", `Aprovadas (${f("aprovada")})`); txt("f-concluida", `Concluídas (${f("concluida")})`);
      num("badge-pendentes", f("pendente")); desenhar();
    };
    $$("[data-filter]").forEach(b => b.addEventListener("click", () => {
      filtro = b.dataset.filter;
      $$("[data-filter]").forEach(x => { const a = x === b;
        x.className = "px-3.5 py-1.5 rounded-full font-body text-label-md " + (a ? "bg-primary text-on-primary" : "bg-surface-container-low text-on-surface-variant hover:bg-surface-container"); });
      desenhar();
    }));
    $("#busca-voluntario")?.addEventListener("input", desenhar);
    ligarDecisoes(carregar); await carregar();
  }
  async function minhasVagas() {
    let vs = [], cs = [], editando = null;
    const el = lista("minhas-vagas");
    const desenhar = () => {
      el.innerHTML = vs.length ? vs.map(v => `<article data-component-id="card-action" data-component-type="card" data-component-variant="action" class="bg-surface-container-lowest border border-outline-variant rounded-lg p-6 flex flex-col justify-between gap-5 h-full">
        <div class="flex flex-col gap-3"><header class="flex items-center justify-between gap-2">
          <span class="inline-flex items-center px-3 py-1 rounded-full bg-secondary-container text-on-secondary-container font-body text-label-md">${esc(v.categoria || "Geral")}</span>
          <span class="inline-flex items-center gap-1.5 px-3 py-1 rounded-full ${v.status === "ABERTA" ? "bg-success-container text-on-success-container" : "bg-surface-container-high text-on-surface-variant"} font-body text-label-md">${v.status === "ABERTA" ? "Aberta" : "Encerrada"}</span></header>
          <h3 class="font-headline text-title-lg text-on-surface" data-design-text-token="title-lg">${esc(v.tituloVaga)}</h3>
          <div class="flex flex-col gap-2 text-on-surface-variant">
            <div class="flex items-center gap-2"><span class="material-symbols-outlined text-title-md text-primary" aria-hidden="true">calendar_today</span><span class="font-body text-body-md tabular-nums">${fmt(v.dataEvento)}</span></div>
            <div class="flex items-center gap-2"><span class="material-symbols-outlined text-title-md text-primary" aria-hidden="true">location_on</span><span class="font-body text-body-md">${esc(v.local)}</span></div>
            <div class="flex items-center gap-2"><span class="material-symbols-outlined text-title-md text-primary" aria-hidden="true">group</span><span class="font-body text-body-md tabular-nums">${v.vagasDisponiveis} de ${v.vagasLimite} vagas disponíveis</span></div></div></div>
        <footer class="pt-4 border-t border-outline-variant flex flex-wrap items-center gap-3">
          <button type="button" data-editar="${v.idVaga}" class="flex-1 inline-flex items-center justify-center px-4 py-2 rounded border border-outline-variant text-primary font-body text-label-lg hover:bg-surface-container-low"><span data-design-text-token="label-lg">Editar</span></button>
          <button type="button" data-candidatos="${v.idVaga}" class="flex-1 inline-flex items-center justify-center gap-1.5 px-4 py-2 rounded bg-primary text-on-primary font-body text-label-lg hover:bg-success"><span data-design-text-token="label-lg">Ver candidaturas (${v.totalCandidaturas})</span></button></footer></article>`).join("")
        : vazio("Você ainda não publicou oportunidades.", ["/ong/PublicarOportunidade.html", "Publicar oportunidade"]);
    };
    const carregar = async () => { [vs, cs] = await Promise.all([request("/oportunidades/minhas"), request("/instituicoes/candidaturas")]); desenhar(); };
    const fechar = id => $("#" + id).classList.add("hidden");
    el.addEventListener("click", e => {
      const ed = e.target.closest("[data-editar]"), ca = e.target.closest("[data-candidatos]");
      if (ed) { const v = vs.find(x => x.idVaga == ed.dataset.editar); editando = v.idVaga;
        $("#edit-title").value = v.tituloVaga; $("#edit-cat").value = v.categoria; $("#edit-vagas").value = v.vagasLimite; $("#edit-status").value = v.status;
        $("#edit-local").value = v.local; $("#edit-data").value = v.dataEvento; $("#edit-desc").value = v.descricao; $("#edit-modal").classList.remove("hidden"); }
      if (ca) { const v = vs.find(x => x.idVaga == ca.dataset.candidatos); $("#candidates-opp-title").textContent = v.tituloVaga;
        const l = cs.filter(c => c.idVaga === v.idVaga);
        $('[data-cv="candidatos-lista"]').innerHTML = l.length ? l.map(c => `<div class="py-3 flex flex-col gap-1"><div class="flex items-center justify-between gap-3">
          <span class="font-body text-title-md text-on-surface">${esc(c.nomeVoluntario)}</span>${badge(c.statusCandidatura)}</div>
          <p class="font-body text-body-md text-on-surface-variant">${esc(c.emailVoluntario)}${c.telefoneVoluntario ? " • " + esc(c.telefoneVoluntario) : ""}</p>
          ${c.habilidadesVoluntario ? `<p class="font-body text-label-md text-on-surface-variant">Habilidades: ${esc(c.habilidadesVoluntario)}</p>` : ""}
          ${c.disponibilidadeVoluntario ? `<p class="font-body text-label-md text-on-surface-variant">Disponibilidade: ${esc(c.disponibilidadeVoluntario)}</p>` : ""}</div>`).join("")
          : `<p class="py-3 font-body text-body-md text-on-surface-variant">Nenhum voluntário se candidatou ainda.</p>`;
        $("#candidates-modal").classList.remove("hidden"); }
    });
    $$("#edit-modal button").forEach(b => { if (!b.dataset.cv && !b.getAttribute("aria-label")) b.onclick = () => fechar("edit-modal"); });
    $("#edit-modal [aria-label]").onclick = () => fechar("edit-modal");
    $("#candidates-modal [aria-label]").onclick = () => fechar("candidates-modal");
    $("#candidates-modal > div > div:last-child button, #candidates-modal button:last-of-type")?.addEventListener("click", () => fechar("candidates-modal"));
    $('[data-cv="salvar-edicao"]').onclick = async () => {
      try {
        await send("PUT", "/oportunidades/" + editando, { tituloVaga: val("edit-title"), categoria: val("edit-cat"), vagasLimite: Number(val("edit-vagas")),
          status: val("edit-status"), local: val("edit-local"), dataEvento: val("edit-data"), descricao: val("edit-desc") });
        fechar("edit-modal"); await carregar();
      } catch (e) { alertError(e); }
    };
    await carregar();
  }
  function publicar() {
    window.handlePublish = async e => {
      e.preventDefault();
      const campos = $$("#publish-form input[required], #publish-form select[required], #publish-form textarea[required]");
      let ok = true;
      campos.forEach(f => { const m = f.parentElement.querySelector(".error-msg"), v = !!f.value.trim(); ok = ok && v;
        f.classList.toggle("border-error", !v); f.classList.toggle("border-outline-variant", v); m?.classList.toggle("hidden", v); });
      if (!ok) return;
      try {
        await send("POST", "/oportunidades", { titulo: val("titulo"), categoria: val("categoria"), local: val("local"), vagas: Number(val("vagas")),
          dataEvento: val("data-evento"), habilidades: val("habilidades-req"), descricao: val("descricao-ativ") });
        $("#publish-form").reset(); $("#publish-success").classList.remove("hidden"); window.scrollTo({ top: 0, behavior: "smooth" });
      } catch (err) { alertError(err); }
    };
  }

  // ---------- inicialização
  document.addEventListener("DOMContentLoaded", async () => {
    login(); cadastros(); index();
    const me = await guarda(); if (!me) return;
    const pagina = location.pathname.split("/").pop();
    const mapa = { "DashboardVoluntario.html": dashboard, "MinhasInscricoes.html": inscricoes, "ExplorarOportunidades.html": explorar, "DetalhesOportunidade.html": detalhe,
      "PerfilVoluntario.html": () => perfil(me), "PainelOng.html": async () => { perfilOng(me); await painel(); }, "GerenciarInscricoesOng.html": gerenciar,
      "MinhasOportunidades.html": minhasVagas, "PublicarOportunidade.html": publicar };
    try { await mapa[pagina]?.(); } catch (e) { console.error(e); alertError(e); }
    if (me.tipo === "ong" && !["PainelOng.html", "GerenciarInscricoesOng.html"].includes(pagina)) {
      request("/instituicoes/candidaturas").then(cs => num("badge-pendentes", cs.filter(c => c.statusCandidatura === "PENDENTE").length)).catch(() => {});
    }
  });
})();
