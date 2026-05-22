package com.example.innoteach;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.EditText;
import android.widget.RadioGroup;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.example.innoteach.data.DataManager;
import com.example.innoteach.databinding.ActivityLoginBinding;

public class LoginActivity extends AppCompatActivity {
    private ActivityLoginBinding binding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        
        // Initialize dynamic DataManager
        DataManager.getInstance(this);

        binding = ActivityLoginBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        binding.btnLogin.setOnClickListener(v -> {
            String email = binding.etEmail.getText().toString().trim();
            String pass = binding.etPassword.getText().toString().trim();

            if (TextUtils.isEmpty(email) || TextUtils.isEmpty(pass)) {
                Toast.makeText(this, "Please fill in both fields", Toast.LENGTH_SHORT).show();
                return;
            }

            String selectedRole = "student";
            if (binding.rgRoleLogin.getCheckedRadioButtonId() == R.id.rb_admin_login) {
                selectedRole = "admin";
            }

            boolean success = DataManager.getInstance().login(email, pass, selectedRole);
            if (success) {
                startActivity(new Intent(this, MainActivity.class));
                finish();
            } else {
                Toast.makeText(this, "Access Denied!\nUse admin/admin123 OR test@innoteach.com/123456", Toast.LENGTH_LONG).show();
            }
        });

        binding.tvRegister.setOnClickListener(v -> {
            AlertDialog.Builder builder = new AlertDialog.Builder(LoginActivity.this);
            View view = getLayoutInflater().inflate(R.layout.dialog_register, null);
            builder.setView(view);
            AlertDialog dialog = builder.create();

            // Set window background to transparent to allow rounded card corners to show
            if (dialog.getWindow() != null) {
                dialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);
            }

            view.findViewById(R.id.btn_register).setOnClickListener(regBtn -> {
                EditText etEmail = view.findViewById(R.id.et_email_register);
                EditText etPass = view.findViewById(R.id.et_password_register);
                RadioGroup rgRole = view.findViewById(R.id.rg_role_register);

                if (etEmail != null && etPass != null) {
                    String emailReg = etEmail.getText().toString().trim();
                    String passReg = etPass.getText().toString().trim();

                    if (TextUtils.isEmpty(emailReg) || TextUtils.isEmpty(passReg)) {
                        Toast.makeText(LoginActivity.this, "Please fill all fields", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    String role = "student";
                    if (rgRole != null) {
                        int checkedId = rgRole.getCheckedRadioButtonId();
                        if (checkedId == R.id.rb_admin) {
                            role = "admin";
                        }
                    }

                    DataManager.getInstance().register(emailReg, passReg, role);
                    Toast.makeText(LoginActivity.this, "Registration Successful! Log in as " + role, Toast.LENGTH_SHORT).show();
                    dialog.dismiss();
                }
            });

            dialog.show();
        });
    }
}