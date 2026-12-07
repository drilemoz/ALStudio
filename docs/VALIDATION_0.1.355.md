# Validação 0.1.355 (356)

Workflow 9 (0.1.353): AssertionError em tools/test_export_compact_ui_contract.py:27, antes do build Android. Contrato atualizado para verificar as propriedades persistidas e seus defaults em PreviewOutputMode.kt. Teste corrigido, contrato de limpeza e sincronização de versão executados com sucesso. A limpeza só ocorre na primeira criação do motor em cada processo, restringe nomes por UUID e não percorre subdiretórios. Não retoma renderizações parciais nem recupera publicações interrompidas. Suíte integral e compilação Android não confirmadas localmente.
