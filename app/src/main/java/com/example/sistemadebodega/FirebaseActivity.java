package com.example.sistemadebodega;

import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.example.sistemadebodega.model.EmpleadoFirebase;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class FirebaseActivity extends AppCompatActivity {

    private EditText etNombreEmpleado;
    private Spinner spRolEmpleado;
    private Button btnEnviarFirebase;
    private Button btnListarFirebase;
    private ListView lvEmpleadosFirebase;

    private DatabaseReference empleadosRef;
    private ArrayAdapter<String> listaAdapter;
    private final List<String> listaMostrar = new ArrayList<>();

    private final List<String> rolesBodega = Arrays.asList(
            "Recepcionista de mercadería",
            "Operario / Almacenista",
            "Preparador de pedidos (picker / packer)",
            "Despachador",
            "Encargado de inventario",
            "Supervisor o jefe de bodega"
    );

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_firebase);

        etNombreEmpleado = findViewById(R.id.etNombreEmpleado);
        spRolEmpleado = findViewById(R.id.spRolEmpleado);
        btnEnviarFirebase = findViewById(R.id.btnEnviarFirebase);
        btnListarFirebase = findViewById(R.id.btnListarFirebase);
        lvEmpleadosFirebase = findViewById(R.id.lvEmpleadosFirebase);

        ArrayAdapter<String> rolesAdapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                rolesBodega
        );
        rolesAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spRolEmpleado.setAdapter(rolesAdapter);

        empleadosRef = FirebaseDatabase.getInstance().getReference("empleados_bodega");

        listaAdapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_list_item_1,
                listaMostrar
        );
        lvEmpleadosFirebase.setAdapter(listaAdapter);

        btnEnviarFirebase.setOnClickListener(v -> enviarEmpleado());
        btnListarFirebase.setOnClickListener(v -> cargarListaEmpleados());
    }

    private void enviarEmpleado() {
        String nombre = etNombreEmpleado.getText().toString().trim();
        String rolSeleccionado = spRolEmpleado.getSelectedItem().toString();

        if (nombre.isEmpty()) {
            Toast.makeText(this, "Ingresa el nombre del empleado", Toast.LENGTH_SHORT).show();
            return;
        }

        String id = empleadosRef.push().getKey();
        if (id == null) {
            Toast.makeText(this, "No se pudo generar el identificador", Toast.LENGTH_SHORT).show();
            return;
        }

        EmpleadoFirebase empleado = new EmpleadoFirebase(id, nombre, rolSeleccionado);
        empleadosRef.child(id).setValue(empleado)
                .addOnSuccessListener(unused -> {
                    etNombreEmpleado.setText("");
                    spRolEmpleado.setSelection(0);
                    Toast.makeText(FirebaseActivity.this, "Guardado en Firebase", Toast.LENGTH_SHORT).show();
                })
                .addOnFailureListener(e ->
                        Toast.makeText(FirebaseActivity.this, "Error al guardar: " + e.getMessage(), Toast.LENGTH_LONG).show());
    }

    private void cargarListaEmpleados() {
        empleadosRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                listaMostrar.clear();
                for (DataSnapshot hijo : snapshot.getChildren()) {
                    EmpleadoFirebase emp = hijo.getValue(EmpleadoFirebase.class);
                    if (emp != null) {
                        listaMostrar.add(emp.getNombreEmpleado() + " - " + emp.getRol());
                    }
                }
                listaAdapter.notifyDataSetChanged();
                Toast.makeText(FirebaseActivity.this, "Registros cargados: " + listaMostrar.size(), Toast.LENGTH_SHORT).show();
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(FirebaseActivity.this, "Error al cargar lista: " + error.getMessage(), Toast.LENGTH_LONG).show();
            }
        });
    }
}