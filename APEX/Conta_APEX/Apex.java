package Conta_APEX;

import Conta_APEX.Categoria.CategoriaRepository;
import Conta_APEX.Categoria.CategoriaRepositoryMemoria;
import Conta_APEX.Categoria.Service.CategoriaService;
import Conta_APEX.Conta.ContaRepository;
import Conta_APEX.Conta.ContaRepositoryMemoria;
import Conta_APEX.Conta.Service.ContaService;
import Conta_APEX.Transacao.Service.TransacaoService;
import Conta_APEX.Transacao.TransacaoRepository;
import Conta_APEX.Transacao.TransacaoRepositoryMemoria;
import Conta_APEX.Usuario.Pbkdf2SenhaEncoder;
import Conta_APEX.Usuario.SenhaEncoder;
import Conta_APEX.Usuario.Service.CadastroUsuarioService;
import Conta_APEX.Usuario.Service.LoginService;
import Conta_APEX.Usuario.Service.PerfilUsuarioService;
import Conta_APEX.Usuario.UsuarioRepository;
import Conta_APEX.Usuario.UsuarioRepositoryMemoria;

public class Apex {

        public static void main(String[] args) {
                UsuarioRepository usuarioRepository = new UsuarioRepositoryMemoria();
                SenhaEncoder senhaEncoder = new Pbkdf2SenhaEncoder();
                CadastroUsuarioService cadastroService = new CadastroUsuarioService(usuarioRepository, senhaEncoder);
                LoginService loginService = new LoginService(usuarioRepository, senhaEncoder);
                PerfilUsuarioService perfilService = new PerfilUsuarioService(usuarioRepository, senhaEncoder);

                ContaRepository contaRepository = new ContaRepositoryMemoria();
                CategoriaRepository categoriaRepository = new CategoriaRepositoryMemoria();
                TransacaoRepository transacaoRepository = new TransacaoRepositoryMemoria();
                ContaService contaService = new ContaService(contaRepository);
                CategoriaService categoriaService = new CategoriaService(categoriaRepository);
                TransacaoService transacaoService = new TransacaoService(
                                transacaoRepository, contaRepository, categoriaRepository);

                MenuTerminal menu = new MenuTerminal(cadastroService, loginService, perfilService,
                                contaService, categoriaService, transacaoService);
                menu.iniciar();
        }
}