CONECTAVOLUNTÁRIO — FRONTEND ORGANIZADO
=========================================

ESTRUTURA
---------
index.html
  Página pública inicial. Foi mantida a versão do pacote anterior.

auth/
  Login.html
  CadastroVoluntario.html
  CadastroOng.html

voluntario/
  DashboardVoluntario.html
  ExplorarOportunidades.html
  MinhasInscricoes.html
  PerfilVoluntario.html

ong/
  PainelOng.html
  MinhasOportunidades.html
  PublicarOportunidade.html
  GerenciarInscricoesOng.html

oportunidades/
  DetalhesOportunidade.html

DECISÕES DE ORGANIZAÇÃO
-----------------------
- As telas novas do Stitch foram usadas para login, cadastros, dashboard do voluntário,
  exploração, inscrições do voluntário, painel da ONG e gerenciamento de inscrições.
- As telas antigas foram preservadas para a página pública inicial, perfil do voluntário,
  detalhes da oportunidade, publicação e listagem de oportunidades da ONG.
- Os dashboards internos do voluntário e da ONG foram separados, pois são experiências
  diferentes. A página pública inicial antiga foi mantida.
- Os nomes dos arquivos foram padronizados e os links internos foram reescritos para
  apontar para os caminhos desta estrutura.
- CSS e JavaScript que estavam embutidos nos HTMLs foram mantidos dentro dos respectivos
  arquivos. O Tailwind, fontes, ícones e algumas imagens continuam sendo carregados por
  URLs externas, como estavam nos arquivos exportados pelo Stitch.

COMO USAR
---------
1. Extraia a pasta frontend para dentro do seu projeto.
2. Se já existir uma pasta frontend, faça uma cópia de segurança antes de substituir.
3. Abra index.html no navegador ou use a extensão Live Server no VS Code.
4. Navegue pelos links para conferir as telas.
5. Não espere que login, cadastro, inscrições ou publicação salvem dados de verdade:
   estes HTMLs são interfaces. A integração com o backend Java será feita depois.

OBSERVAÇÃO IMPORTANTE
--------------------
Os formulários e botões ainda podem conter comportamentos demonstrativos do Stitch.
Esta organização corrige nomes, estrutura e navegação entre páginas; não implementa
autenticação real, API ou persistência de dados.
