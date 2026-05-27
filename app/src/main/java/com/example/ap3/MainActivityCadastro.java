// MainActivityCadastro.java
package com.example.ap3;

import androidx.appcompat.app.AppCompatActivity;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

public class MainActivityCadastro extends AppCompatActivity {

    private EditText editNome, editNomePublico, editIdade, editCurso, editEmail, editSenha;
    private Button btnCadastrar;
    private DatabaseHelper databaseHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.tela_cadastro);

        // Inicializar DatabaseHelper
        databaseHelper = new DatabaseHelper(this);

        // Inicializar views
        editNome = findViewById(R.id.editNome);
        editNomePublico = findViewById(R.id.editNomePublico);
        editIdade = findViewById(R.id.editIdade);
        editCurso = findViewById(R.id.editCurso);
        editEmail = findViewById(R.id.editEmail);
        editSenha = findViewById(R.id.editSenha);
        btnCadastrar = findViewById(R.id.btnCadastrar);

        // Configurar clique do botão
        btnCadastrar.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                realizarCadastro();
            }
        });
    }

    private void realizarCadastro() {
        // Pegar valores dos campos
        String nomeCompleto = editNome.getText().toString().trim();
        String nomePublico = editNomePublico.getText().toString().trim();
        String idadeStr = editIdade.getText().toString().trim();
        String curso = editCurso.getText().toString().trim();
        String email = editEmail.getText().toString().trim();
        String senha = editSenha.getText().toString().trim();

        // Validar campos
        if (nomeCompleto.isEmpty()) {
            editNome.setError("Nome completo é obrigatório");
            editNome.requestFocus();
            return;
        }

        if (nomePublico.isEmpty()) {
            editNomePublico.setError("Nome público é obrigatório");
            editNomePublico.requestFocus();
            return;
        }

        if (idadeStr.isEmpty()) {
            editIdade.setError("Idade é obrigatória");
            editIdade.requestFocus();
            return;
        }

        int idade = Integer.parseInt(idadeStr);
        if (idade < 16) {
            editIdade.setError("Idade mínima é 16 anos");
            editIdade.requestFocus();
            return;
        }

        if (curso.isEmpty()) {
            editCurso.setError("Curso é obrigatório");
            editCurso.requestFocus();
            return;
        }

        if (email.isEmpty()) {
            editEmail.setError("Email é obrigatório");
            editEmail.requestFocus();
            return;
        }

        if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            editEmail.setError("Email inválido");
            editEmail.requestFocus();
            return;
        }

        if (senha.isEmpty()) {
            editSenha.setError("Senha é obrigatória");
            editSenha.requestFocus();
            return;
        }

        if (senha.length() < 6) {
            editSenha.setError("Senha deve ter no mínimo 6 caracteres");
            editSenha.requestFocus();
            return;
        }

        // Verificar se email já existe
        if (databaseHelper.emailExiste(email)) {
            editEmail.setError("Email já cadastrado");
            editEmail.requestFocus();
            return;
        }

        // Tentar cadastrar (foto opcional por enquanto)
        boolean sucesso = databaseHelper.cadastrarUsuario(
                nomeCompleto, nomePublico, idade, curso, email, senha, null
        );

        if (sucesso) {
            Toast.makeText(this, "Cadastro realizado com sucesso!", Toast.LENGTH_LONG).show();

            // Limpar campos
            limparCampos();

            // Redirecionar para tela de login ou feed
            Intent intent = new Intent(MainActivityCadastro.this, MainActivityFEED.class);
            startActivity(intent);
            finish();
        } else {
            Toast.makeText(this, "Erro ao cadastrar. Tente novamente.", Toast.LENGTH_SHORT).show();
        }
    }

    private void limparCampos() {
        editNome.setText("");
        editNomePublico.setText("");
        editIdade.setText("");
        editCurso.setText("");
        editEmail.setText("");
        editSenha.setText("");
    }
}