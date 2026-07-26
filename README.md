# EnglshWidget 📚

Um widget de vocabulário elegante para Android, desenvolvido com **Jetpack Compose** e **Glance**, que permite aprender palavras em diferentes idiomas (Inglês e Italiano). O app utiliza uma abordagem híbrida, consumindo a **Free Dictionary API** para conteúdo em inglês e arquivos JSON locais para italiano.

## 📝 Artigo
Eu escrevi um artigo detalhando o processo de criação deste widget, os desafios técnicos com Jetpack Glance, WorkManager e a arquitetura híbrida de dados:

👉 [Como criei um Widget de vocabulário inteligente para Android com Jetpack Glance](https://dev.to/adenilson_r_silva/como-criei-um-widget-de-vocabulario-inteligente-para-android-com-jetpack-glance-4ajc)

## 🚀 Funcionalidades
- **Widget Dinâmico:** Atualização periódica na tela inicial.
- **Sistema Híbrido:** Integração inteligente com API REST e fallback local (JSON).
- **Indicador Visual:** Um asterisco (*) ao lado da palavra indica que ela foi buscada em tempo real pela API.
- **Design:** Interface limpa e minimalista inspirada em post-its.
- **Curadoria:** Conteúdo em italiano curado e estruturado.

## 📸 Preview

<p align="center">
  <img src="screenshots/Captura de ecrã 2026-07-26 180347.png" alt="Widget em funcionamento" width="300">
</p>

## 🛠 Como rodar
1. Clone este repositório.
2. Abra no Android Studio (versão mais recente recomendada).
3. Sincronize o Gradle.
4. Faça o build do projeto e deploy no seu emulador ou dispositivo físico.

## 🤝 Contribuições
Contribuições são muito bem-vindas! Sinta-se à vontade para abrir uma *Issue* ou enviar um *Pull Request*.

## 📝 Licença
Este projeto está sob a licença MIT. Veja o arquivo [LICENSE](LICENSE) para mais detalhes.

---
*Desenvolvido por A.R.S.*
