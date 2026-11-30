package br.com.conectavoluntario.controllers;

import br.com.conectavoluntario.models.*;
import br.com.conectavoluntario.storage.TxtStore;
import br.com.conectavoluntario.security.*;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import java.time.*;
import java.util.*;

/** API REST que atende cadastro, login, oportunidades e candidaturas. */
@RestController
@RequestMapping("/api")
@CrossOrigin(origins="*")
public class ApiController {
    private final TxtStore db;
    private final SessaoService sessoes;
    public ApiController(TxtStore db, SessaoService sessoes) { this.db=db; this.sessoes=sessoes; }

    @PostMapping("/auth/cadastro/voluntario")
    public ResponseEntity<?> cadastrarVoluntario(@RequestBody Map<String,Object> d) {
        String nome=t(d,"nome"), cpf=t(d,"cpf"), email=t(d,"email").toLowerCase(), senha=t(d,"senha");
        LocalDate nasc=data(d.get("dataNascimento"));
        if(nome.isBlank()||cpf.isBlank()||email.isBlank()||nasc==null) return erro(400,"Preencha nome, CPF, e-mail e nascimento.");
        if(!senhaValida(senha)) return erro(400,"A senha deve ter pelo menos 8 caracteres e um número.");
        if(Period.between(nasc,LocalDate.now()).getYears()<18) return erro(400,"É necessário ter pelo menos 18 anos.");
        List<Voluntario> lista=db.listar("voluntarios",Voluntario.class);
        if(lista.stream().anyMatch(v->v.getEmail().equalsIgnoreCase(email))) return erro(409,"E-mail já cadastrado.");
        if(lista.stream().anyMatch(v->digitos(v.getCpf()).equals(digitos(cpf)))) return erro(409,"CPF já cadastrado.");
        Voluntario v=new Voluntario();
        v.setIdVoluntario(db.proximoId("voluntarios",Voluntario.class,"getIdVoluntario"));
        v.setNome(nome);v.setCpf(cpf);v.setDataNascimento(nasc);v.setEmail(email);v.setSenha(SenhaUtil.hash(senha));
        v.setTelefone(t(d,"telefone"));v.setCidade(t(d,"cidade"));v.setHabilidades(t(d,"habilidades"));v.setDisponibilidade(t(d,"disponibilidade"));
        lista.add(v);db.salvar("voluntarios",lista);
        return ResponseEntity.status(201).body(Map.of("id",v.getIdVoluntario(),"nome",v.getNome(),"email",v.getEmail()));
    }

    @PostMapping("/auth/cadastro/ong")
    public ResponseEntity<?> cadastrarOng(@RequestBody Map<String,Object> d) {
        String nome=primeiro(d,"razaoSocial","nome","nomeOng"),cnpj=t(d,"cnpj"),email=t(d,"email").toLowerCase(),senha=t(d,"senha");
        if(nome.isBlank()||cnpj.isBlank()||email.isBlank()) return erro(400,"Preencha nome, CNPJ e e-mail.");
        if(!senhaValida(senha)) return erro(400,"A senha deve ter pelo menos 8 caracteres e um número.");
        List<Instituicao> lista=db.listar("instituicoes",Instituicao.class);
        if(lista.stream().anyMatch(i->i.getEmail().equalsIgnoreCase(email))) return erro(409,"E-mail já cadastrado.");
        if(lista.stream().anyMatch(i->digitos(i.getCnpj()).equals(digitos(cnpj)))) return erro(409,"CNPJ já cadastrado.");
        Instituicao i=new Instituicao();i.setIdInstituicao(db.proximoId("instituicoes",Instituicao.class,"getIdInstituicao"));
        i.setRazaoSocial(nome);i.setCnpj(cnpj);i.setEmail(email);i.setSenha(SenhaUtil.hash(senha));
        i.setCidade(primeiro(d,"cidade","cidadeOng"));i.setResponsavel(t(d,"responsavel"));i.setTelefone(t(d,"telefone"));i.setCausaPrincipal(primeiro(d,"causaPrincipal","causa","area"));i.setDescricao(t(d,"descricao"));
        lista.add(i);db.salvar("instituicoes",lista);
        return ResponseEntity.status(201).body(Map.of("id",i.getIdInstituicao(),"nome",i.getRazaoSocial(),"email",i.getEmail()));
    }

    @PostMapping("/auth/login")
    public ResponseEntity<?> login(@RequestBody Map<String,Object> d) {
        String tipo=t(d,"tipo").toLowerCase(),email=t(d,"email").toLowerCase(),senha=t(d,"senha");
        if(tipo.equals("ong")||tipo.equals("instituicao")) {
            for(Instituicao i:db.listar("instituicoes",Instituicao.class))
                if(i.getEmail().equalsIgnoreCase(email)&&SenhaUtil.confere(senha,i.getSenha())) {
                    String token=sessoes.criar("ong",i.getIdInstituicao(),i.getRazaoSocial(),email);
                    return ResponseEntity.ok(Map.of("token",token,"tipo","ong","id",i.getIdInstituicao(),"nome",i.getRazaoSocial(),"redirect","/ong/PainelOng.html"));
                }
        } else {
            for(Voluntario v:db.listar("voluntarios",Voluntario.class))
                if(v.getEmail().equalsIgnoreCase(email)&&SenhaUtil.confere(senha,v.getSenha())) {
                    String token=sessoes.criar("voluntario",v.getIdVoluntario(),v.getNome(),email);
                    return ResponseEntity.ok(Map.of("token",token,"tipo","voluntario","id",v.getIdVoluntario(),"nome",v.getNome(),"redirect","/voluntario/DashboardVoluntario.html"));
                }
        }
        return erro(401,"E-mail, senha ou perfil incorretos.");
    }

    @PostMapping("/auth/logout")
    public Map<String,String> logout(@RequestHeader(value="Authorization",required=false) String token) {
        sessoes.remover(token); return Map.of("mensagem","Sessão encerrada.");
    }
    
    
    @GetMapping("/auth/me")
    public ResponseEntity<?> me(@RequestHeader(value="Authorization",required=false) String token) {
        SessaoService.Sessao s=sessoes.obter(token);
        if(s==null) return erro(401,"Sessão expirada.");
        Map<String,Object> m=new LinkedHashMap<>();
        m.put("id",s.id());m.put("tipo",s.tipo());
        if("voluntario".equals(s.tipo())) {
            Voluntario v=db.listar("voluntarios",Voluntario.class).stream().filter(x->Objects.equals(x.getIdVoluntario(),s.id())).findFirst().orElse(null);
            if(v==null) return erro(404,"Voluntário não encontrado.");
            m.put("nome",v.getNome());m.put("email",v.getEmail());m.put("cpf",v.getCpf());
            m.put("dataNascimento",v.getDataNascimento()==null?"":v.getDataNascimento().toString());
            m.put("telefone",nv(v.getTelefone()));m.put("cidade",nv(v.getCidade()));m.put("habilidades",nv(v.getHabilidades()));m.put("disponibilidade",nv(v.getDisponibilidade()));
        } else {
            Instituicao i=db.listar("instituicoes",Instituicao.class).stream().filter(x->Objects.equals(x.getIdInstituicao(),s.id())).findFirst().orElse(null);
            if(i==null) return erro(404,"Instituição não encontrada.");
            m.put("nome",i.getRazaoSocial());m.put("email",i.getEmail());m.put("cnpj",i.getCnpj());m.put("telefone",nv(i.getTelefone()));
            m.put("causaPrincipal",nv(i.getCausaPrincipal()));m.put("descricao",nv(i.getDescricao()));m.put("cidade",nv(i.getCidade()));m.put("responsavel",nv(i.getResponsavel()));
        }
        return ResponseEntity.ok(m);
    }

    @PutMapping("/auth/me")
    public ResponseEntity<?> atualizarPerfil(@RequestHeader(value="Authorization",required=false) String token,@RequestBody Map<String,Object> d) {
        SessaoService.Sessao s=sessoes.obter(token);
        if(s==null) return erro(401,"Sessão expirada.");
        if("voluntario".equals(s.tipo())) {
            List<Voluntario> lista=db.listar("voluntarios",Voluntario.class);
            Voluntario v=lista.stream().filter(x->Objects.equals(x.getIdVoluntario(),s.id())).findFirst().orElse(null);
            if(v==null) return erro(404,"Voluntário não encontrado.");
            if(!t(d,"nome").isBlank()) v.setNome(t(d,"nome"));
            if(d.containsKey("dataNascimento")) {
                LocalDate n=data(d.get("dataNascimento"));
                if(n==null||Period.between(n,LocalDate.now()).getYears()<18) return erro(400,"Data de nascimento inválida (mínimo 18 anos).");
                v.setDataNascimento(n);
            }
            if(d.containsKey("telefone")) v.setTelefone(t(d,"telefone"));
            if(d.containsKey("cidade")) v.setCidade(t(d,"cidade"));
            if(d.containsKey("habilidades")) v.setHabilidades(t(d,"habilidades"));
            if(d.containsKey("disponibilidade")) v.setDisponibilidade(t(d,"disponibilidade"));
            db.salvar("voluntarios",lista);
        } else {
            List<Instituicao> lista=db.listar("instituicoes",Instituicao.class);
            Instituicao i=lista.stream().filter(x->Objects.equals(x.getIdInstituicao(),s.id())).findFirst().orElse(null);
            if(i==null) return erro(404,"Instituição não encontrada.");
            String nome=primeiro(d,"razaoSocial","nome");
            if(!nome.isBlank()) i.setRazaoSocial(nome);
            if(d.containsKey("telefone")) i.setTelefone(t(d,"telefone"));
            if(d.containsKey("causaPrincipal")) i.setCausaPrincipal(t(d,"causaPrincipal"));
            if(d.containsKey("descricao")) i.setDescricao(t(d,"descricao"));
            if(d.containsKey("cidade")) i.setCidade(t(d,"cidade"));
            if(d.containsKey("responsavel")) i.setResponsavel(t(d,"responsavel"));
            db.salvar("instituicoes",lista);
        }
        return me(token);
    }

    @GetMapping("/oportunidades")
    public List<Map<String,Object>> oportunidades(@RequestParam(required=false) String busca,@RequestParam(required=false) String cidade,@RequestParam(required=false) String categoria) {
        List<Instituicao> is=db.listar("instituicoes",Instituicao.class);List<Candidatura> cs=db.listar("candidaturas",Candidatura.class);
        return db.listar("oportunidades",Vaga.class).stream().filter(v->!"ENCERRADA".equalsIgnoreCase(v.getStatus()))
            .filter(v->busca==null||busca.isBlank()||(v.getTituloVaga()+" "+v.getDescricao()+" "+v.getLocal()).toLowerCase().contains(busca.toLowerCase()))
            .filter(v->cidade==null||cidade.isBlank()||(v.getLocal()!=null&&v.getLocal().toLowerCase().contains(cidade.toLowerCase())))
            .filter(v->categoria==null||categoria.isBlank()||categoria.equalsIgnoreCase(v.getCategoria()))
            .map(v->vagaMap(v,is,cs)).toList();
    }
    @GetMapping("/oportunidades/{id}")
    public ResponseEntity<?> detalhe(@PathVariable Long id) {
        List<Instituicao> is=db.listar("instituicoes",Instituicao.class);List<Candidatura> cs=db.listar("candidaturas",Candidatura.class);
        return db.listar("oportunidades",Vaga.class).stream().filter(v->Objects.equals(v.getIdVaga(),id)).findFirst()
            .<ResponseEntity<?>>map(v->ResponseEntity.ok(vagaMap(v,is,cs))).orElseGet(()->erro(404,"Oportunidade não encontrada."));
    }
    @PostMapping("/oportunidades")
    public ResponseEntity<?> publicar(@RequestHeader(value="Authorization",required=false) String token,@RequestBody Map<String,Object>d) {
        SessaoService.Sessao s=sessoes.obter(token);
        if(s==null||!s.tipo().equals("ong"))return erro(401,"Entre como ONG para publicar.");
        String titulo=primeiro(d,"tituloVaga","titulo"),local=t(d,"local"),descricao=primeiro(d,"descricao","descricaoAtividade");
        LocalDate data=data(d.get("dataEvento"));int limite=num(d.get("vagasLimite"),num(d.get("vagas"),0));
        if(titulo.isBlank()||local.isBlank()||descricao.isBlank()||data==null||limite<1)return erro(400,"Preencha os dados obrigatórios da oportunidade.");
        Vaga v=new Vaga();v.setIdVaga(db.proximoId("oportunidades",Vaga.class,"getIdVaga"));v.setIdInstituicao(s.id());v.setIdCategoria(1L);
        v.setTituloVaga(titulo);v.setLocal(local);v.setDescricao(descricao);v.setHabilidadesRequeridas(primeiro(d,"habilidadesRequeridas","habilidades"));
        v.setCategoria(t(d,"categoria"));v.setVagasLimite(limite);v.setDataEvento(data);v.setStatus("ABERTA");
        db.adicionar("oportunidades",v,Vaga.class);return ResponseEntity.status(201).body(v);
    }
    @PutMapping("/oportunidades/{id}")
    public ResponseEntity<?> editarVaga(@PathVariable Long id,@RequestHeader(value="Authorization",required=false) String token,@RequestBody Map<String,Object>d) {
        SessaoService.Sessao s=sessoes.obter(token);if(s==null||!s.tipo().equals("ong"))return erro(401,"Entre como ONG.");
        List<Vaga> vs=db.listar("oportunidades",Vaga.class);
        Vaga v=vs.stream().filter(x->Objects.equals(x.getIdVaga(),id)).findFirst().orElse(null);
        if(v==null)return erro(404,"Oportunidade não encontrada.");
        if(!Objects.equals(v.getIdInstituicao(),s.id()))return erro(403,"Oportunidade de outra instituição.");
        String titulo=primeiro(d,"tituloVaga","titulo");if(!titulo.isBlank())v.setTituloVaga(titulo);
        if(!t(d,"local").isBlank())v.setLocal(t(d,"local"));
        if(!t(d,"descricao").isBlank())v.setDescricao(t(d,"descricao"));
        if(d.containsKey("habilidadesRequeridas"))v.setHabilidadesRequeridas(t(d,"habilidadesRequeridas"));
        if(d.containsKey("categoria"))v.setCategoria(t(d,"categoria"));
        if(d.get("dataEvento")!=null){LocalDate dt=data(d.get("dataEvento"));if(dt==null)return erro(400,"Data inválida.");v.setDataEvento(dt);}
        if(d.get("vagasLimite")!=null){int l=num(d.get("vagasLimite"),0);if(l<1)return erro(400,"Informe ao menos 1 vaga.");v.setVagasLimite(l);}
        String st=t(d,"status").toUpperCase();
        if(!st.isBlank()){if(!Set.of("ABERTA","ENCERRADA").contains(st))return erro(400,"Status inválido.");v.setStatus(st);}
        db.salvar("oportunidades",vs);
        return ResponseEntity.ok(vagaMap(v,db.listar("instituicoes",Instituicao.class),db.listar("candidaturas",Candidatura.class)));
    }
    @GetMapping("/oportunidades/minhas")
    public ResponseEntity<?> minhasVagas(@RequestHeader(value="Authorization",required=false) String token) {
        SessaoService.Sessao s=sessoes.obter(token);if(s==null||!s.tipo().equals("ong"))return erro(401,"Entre como ONG.");
        List<Instituicao> is=db.listar("instituicoes",Instituicao.class);List<Candidatura> cs=db.listar("candidaturas",Candidatura.class);
        return ResponseEntity.ok(db.listar("oportunidades",Vaga.class).stream().filter(v->Objects.equals(v.getIdInstituicao(),s.id())).map(v->vagaMap(v,is,cs)).toList());
    }

    @PostMapping("/candidaturas")
    public ResponseEntity<?> candidatar(@RequestHeader(value="Authorization",required=false) String token,@RequestBody Map<String,Object>d) {
        SessaoService.Sessao s=sessoes.obter(token);if(s==null||!s.tipo().equals("voluntario"))return erro(401,"Entre como voluntário.");
        Long id=longo(d.get("idVaga"));List<Vaga> vagas=db.listar("oportunidades",Vaga.class);
        Vaga v=vagas.stream().filter(x->Objects.equals(x.getIdVaga(),id)).findFirst().orElse(null);
        if(v==null||!"ABERTA".equalsIgnoreCase(v.getStatus()))return erro(404,"Oportunidade indisponível.");
        List<Candidatura> cs=db.listar("candidaturas",Candidatura.class);
        if(cs.stream().anyMatch(c->Objects.equals(c.getIdVaga(),id)&&Objects.equals(c.getIdVoluntario(),s.id())))return erro(409,"Você já se candidatou.");
        if(ocupadas(cs,id)>=v.getVagasLimite())return erro(409,"Não há mais vagas disponíveis.");
        Candidatura c=new Candidatura();c.setIdCandidatura(db.proximoId("candidaturas",Candidatura.class,"getIdCandidatura"));
        c.setIdVaga(id);c.setIdVoluntario(s.id());c.setDataCandidatura(LocalDate.now());c.setStatusCandidatura("PENDENTE");
        cs.add(c);db.salvar("candidaturas",cs);return ResponseEntity.status(201).body(c);
    }
    @GetMapping("/candidaturas/minhas")
    public ResponseEntity<?> minhasCandidaturas(@RequestHeader(value="Authorization",required=false) String token) {
        SessaoService.Sessao s=sessoes.obter(token);if(s==null||!s.tipo().equals("voluntario"))return erro(401,"Entre como voluntário.");
        return ResponseEntity.ok(candidaturasMap(c->Objects.equals(c.getIdVoluntario(),s.id())));
    }
    @GetMapping("/instituicoes/candidaturas")
    public ResponseEntity<?> candidaturasOng(@RequestHeader(value="Authorization",required=false) String token) {
        SessaoService.Sessao s=sessoes.obter(token);if(s==null||!s.tipo().equals("ong"))return erro(401,"Entre como ONG.");
        Set<Long> ids=new HashSet<>();db.listar("oportunidades",Vaga.class).stream().filter(v->Objects.equals(v.getIdInstituicao(),s.id())).forEach(v->ids.add(v.getIdVaga()));
        return ResponseEntity.ok(candidaturasMap(c->ids.contains(c.getIdVaga())));
    }
    @PatchMapping("/candidaturas/{id}/status")
    public ResponseEntity<?> status(@PathVariable Long id,@RequestHeader(value="Authorization",required=false) String token,@RequestBody Map<String,Object>d) {
        SessaoService.Sessao s=sessoes.obter(token);if(s==null||!s.tipo().equals("ong"))return erro(401,"Entre como ONG.");
        List<Vaga> vs=db.listar("oportunidades",Vaga.class);List<Candidatura> cs=db.listar("candidaturas",Candidatura.class);
        Candidatura c=cs.stream().filter(x->Objects.equals(x.getIdCandidatura(),id)).findFirst().orElse(null);
        if(c==null)return erro(404,"Candidatura não encontrada.");
        Vaga v=vs.stream().filter(x->Objects.equals(x.getIdVaga(),c.getIdVaga())&&Objects.equals(x.getIdInstituicao(),s.id())).findFirst().orElse(null);
        if(v==null)return erro(403,"Candidatura de outra instituição.");
        String st=t(d,"status").toUpperCase();if(!Set.of("PENDENTE","APROVADA","RECUSADA").contains(st))return erro(400,"Status inválido.");
        if(st.equals("APROVADA")&&!"APROVADA".equals(c.getStatusCandidatura())&&ocupadas(cs,v.getIdVaga())>=v.getVagasLimite()&&"RECUSADA".equals(c.getStatusCandidatura()))return erro(409,"Não há mais vagas disponíveis.");
        c.setStatusCandidatura(st);db.salvar("candidaturas",cs);return ResponseEntity.ok(c);
    }

    private static long ocupadas(List<Candidatura> cs,Long idVaga){return cs.stream().filter(c->Objects.equals(c.getIdVaga(),idVaga)&&!"RECUSADA".equals(c.getStatusCandidatura())).count();}
    private static String nv(String s){return s==null?"":s;}
    private Map<String,Object> vagaMap(Vaga v,List<Instituicao> is,List<Candidatura> cs) {
        Map<String,Object> m=new LinkedHashMap<>();
        m.put("idVaga",v.getIdVaga());m.put("idInstituicao",v.getIdInstituicao());m.put("tituloVaga",v.getTituloVaga());m.put("categoria",nv(v.getCategoria()));
        m.put("local",nv(v.getLocal()));m.put("descricao",nv(v.getDescricao()));m.put("habilidadesRequeridas",nv(v.getHabilidadesRequeridas()));
        m.put("vagasLimite",v.getVagasLimite());m.put("dataEvento",v.getDataEvento()==null?"":v.getDataEvento().toString());m.put("status",v.getStatus());
        m.put("nomeInstituicao",is.stream().filter(i->Objects.equals(i.getIdInstituicao(),v.getIdInstituicao())).map(Instituicao::getRazaoSocial).findFirst().orElse(""));
        long oc=ocupadas(cs,v.getIdVaga());
        m.put("vagasPreenchidas",oc);m.put("vagasDisponiveis",Math.max(0,v.getVagasLimite()-oc));
        m.put("totalCandidaturas",cs.stream().filter(c->Objects.equals(c.getIdVaga(),v.getIdVaga())).count());
        m.put("pendentes",cs.stream().filter(c->Objects.equals(c.getIdVaga(),v.getIdVaga())&&"PENDENTE".equals(c.getStatusCandidatura())).count());
        return m;
    }
    private List<Map<String,Object>> candidaturasMap(java.util.function.Predicate<Candidatura> filtro) {
        List<Instituicao> is=db.listar("instituicoes",Instituicao.class);List<Voluntario> vols=db.listar("voluntarios",Voluntario.class);
        List<Candidatura> todas=db.listar("candidaturas",Candidatura.class);List<Vaga> vagas=db.listar("oportunidades",Vaga.class);
        List<Map<String,Object>> out=new ArrayList<>();
        for(Candidatura c:todas) {
            if(!filtro.test(c)) continue;
            Vaga v=vagas.stream().filter(x->Objects.equals(x.getIdVaga(),c.getIdVaga())).findFirst().orElse(null);
            if(v==null) continue;
            Voluntario vol=vols.stream().filter(x->Objects.equals(x.getIdVoluntario(),c.getIdVoluntario())).findFirst().orElse(null);
            Map<String,Object> m=new LinkedHashMap<>();
            m.put("idCandidatura",c.getIdCandidatura());m.put("idVaga",c.getIdVaga());m.put("idVoluntario",c.getIdVoluntario());
            m.put("dataCandidatura",c.getDataCandidatura()==null?"":c.getDataCandidatura().toString());m.put("statusCandidatura",c.getStatusCandidatura());
            m.put("tituloVaga",v.getTituloVaga());m.put("local",nv(v.getLocal()));m.put("dataEvento",v.getDataEvento()==null?"":v.getDataEvento().toString());
            m.put("nomeInstituicao",is.stream().filter(i->Objects.equals(i.getIdInstituicao(),v.getIdInstituicao())).map(Instituicao::getRazaoSocial).findFirst().orElse(""));
            if(vol!=null){m.put("nomeVoluntario",vol.getNome());m.put("emailVoluntario",vol.getEmail());m.put("telefoneVoluntario",nv(vol.getTelefone()));
                m.put("cidadeVoluntario",nv(vol.getCidade()));m.put("habilidadesVoluntario",nv(vol.getHabilidades()));m.put("disponibilidadeVoluntario",nv(vol.getDisponibilidade()));}
            out.add(m);
        }
        return out;
    }

    private static ResponseEntity<Map<String,String>> erro(int status,String msg){return ResponseEntity.status(status).body(Map.of("erro",msg));}
    private static String t(Map<String,Object>d,String k){Object v=d.get(k);return v==null?"":String.valueOf(v).trim();}
    private static String primeiro(Map<String,Object>d,String...ks){for(String k:ks)if(!t(d,k).isBlank())return t(d,k);return "";}
    private static boolean senhaValida(String s){return s.length()>=8&&s.matches(".*\\d.*");}
    private static String digitos(String s){return s==null?"":s.replaceAll("\\D","");}
    private static LocalDate data(Object v){try{return v==null?null:LocalDate.parse(v.toString());}catch(Exception e){return null;}}
    private static Long longo(Object v){try{return Long.valueOf(String.valueOf(v));}catch(Exception e){return null;}}
    private static int num(Object v,int padrao){try{return Integer.parseInt(String.valueOf(v));}catch(Exception e){return padrao;}}
}
