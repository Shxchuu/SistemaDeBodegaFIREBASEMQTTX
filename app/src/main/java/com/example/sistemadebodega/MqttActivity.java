package com.example.sistemadebodega;

import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import org.eclipse.paho.client.mqttv3.IMqttDeliveryToken;
import org.eclipse.paho.client.mqttv3.MqttCallback;
import org.eclipse.paho.client.mqttv3.MqttClient;
import org.eclipse.paho.client.mqttv3.MqttConnectOptions;
import org.eclipse.paho.client.mqttv3.MqttException;
import org.eclipse.paho.client.mqttv3.MqttMessage;
import org.eclipse.paho.client.mqttv3.persist.MemoryPersistence;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class MqttActivity extends AppCompatActivity {

    private static final String BROKER_POR_DEFECTO = "tcp://test.mosquitto.org:1883";

    private TextView tvEstadoMqtt;
    private EditText etBrokerUrl;
    private EditText etTopicoMqtt;
    private EditText etMensajeMqtt;
    private Button btnConectarMqtt;
    private Button btnEnviarMqtt;
    private ListView lvMensajesMqtt;

    private MqttClient mqttClient;
    private String topicoActivo = "bodega/avisos";
    private ArrayAdapter<String> mensajesAdapter;
    private final List<String> listaMensajes = new ArrayList<>();
    private final ExecutorService executor = Executors.newSingleThreadExecutor();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_mqtt);

        tvEstadoMqtt = findViewById(R.id.tvEstadoMqtt);
        etBrokerUrl = findViewById(R.id.etBrokerUrl);
        etTopicoMqtt = findViewById(R.id.etTopicoMqtt);
        etMensajeMqtt = findViewById(R.id.etMensajeMqtt);
        btnConectarMqtt = findViewById(R.id.btnConectarMqtt);
        btnEnviarMqtt = findViewById(R.id.btnEnviarMqtt);
        lvMensajesMqtt = findViewById(R.id.lvMensajesMqtt);

        if (etBrokerUrl.getText().toString().trim().isEmpty()) {
            etBrokerUrl.setText(BROKER_POR_DEFECTO);
        }

        mensajesAdapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_list_item_1,
                listaMensajes
        );
        lvMensajesMqtt.setAdapter(mensajesAdapter);

        btnConectarMqtt.setOnClickListener(v -> conectarYSuscribir());
        btnEnviarMqtt.setOnClickListener(v -> publicarMensaje());
    }

    private void conectarYSuscribir() {
        String broker = etBrokerUrl.getText().toString().trim();
        String topico = etTopicoMqtt.getText().toString().trim();

        if (broker.isEmpty()) {
            broker = BROKER_POR_DEFECTO;
            etBrokerUrl.setText(broker);
        }

        if (topico.isEmpty()) {
            Toast.makeText(this, "Ingresa el tópico", Toast.LENGTH_SHORT).show();
            return;
        }

        topicoActivo = topico;
        actualizarEstado("Conectando...");

        String finalBroker = broker;
        executor.execute(() -> {
            try {
                if (mqttClient != null && mqttClient.isConnected()) {
                    mqttClient.disconnect();
                }

                String clientId = "AndroidBodega_" + UUID.randomUUID().toString().substring(0, 8);
                mqttClient = new MqttClient(finalBroker, clientId, new MemoryPersistence());

                mqttClient.setCallback(new MqttCallback() {
                    @Override
                    public void connectionLost(Throwable cause) {
                        runOnUiThread(() -> actualizarEstado("Conexión perdida"));
                    }

                    @Override
                    public void messageArrived(String topic, MqttMessage message) {
                        String payload = new String(message.getPayload(), StandardCharsets.UTF_8);
                        runOnUiThread(() -> {
                            listaMensajes.add("[" + topic + "] " + payload);
                            mensajesAdapter.notifyDataSetChanged();
                        });
                    }

                    @Override
                    public void deliveryComplete(IMqttDeliveryToken token) {
                    }
                });

                MqttConnectOptions options = new MqttConnectOptions();
                options.setCleanSession(true);
                options.setConnectionTimeout(10);

                mqttClient.connect(options);
                mqttClient.subscribe(topicoActivo, 1);

                runOnUiThread(() -> {
                    actualizarEstado("Conectado y suscrito a: " + topicoActivo);
                    Toast.makeText(MqttActivity.this, "MQTT conectado", Toast.LENGTH_SHORT).show();
                });

            } catch (MqttException e) {
                runOnUiThread(() -> {
                    actualizarEstado("Error de conexión");
                    Toast.makeText(
                            MqttActivity.this,
                            "Error MQTT: " + e.getMessage(),
                            Toast.LENGTH_LONG
                    ).show();
                });
            }
        });
    }

    private void publicarMensaje() {
        String mensajeTexto = etMensajeMqtt.getText().toString().trim();

        if (mensajeTexto.isEmpty()) {
            Toast.makeText(this, "Escribe un mensaje primero", Toast.LENGTH_SHORT).show();
            return;
        }

        if (mqttClient == null || !mqttClient.isConnected()) {
            Toast.makeText(this, "Primero conéctate al bróker MQTT", Toast.LENGTH_SHORT).show();
            return;
        }

        String topicoActual = etTopicoMqtt.getText().toString().trim();
        if (!topicoActual.isEmpty()) {
            topicoActivo = topicoActual;
        }

        executor.execute(() -> {
            try {
                MqttMessage mqttMessage = new MqttMessage(mensajeTexto.getBytes(StandardCharsets.UTF_8));
                mqttMessage.setQos(1);
                mqttClient.publish(topicoActivo, mqttMessage);

                runOnUiThread(() -> {
                    etMensajeMqtt.setText("");
                    Toast.makeText(MqttActivity.this, "Mensaje enviado", Toast.LENGTH_SHORT).show();
                });
            } catch (MqttException e) {
                runOnUiThread(() -> Toast.makeText(
                        MqttActivity.this,
                        "Error al enviar: " + e.getMessage(),
                        Toast.LENGTH_LONG
                ).show());
            }
        });
    }

    private void actualizarEstado(String estado) {
        tvEstadoMqtt.setText("Estado: " + estado);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        executor.execute(() -> {
            try {
                if (mqttClient != null && mqttClient.isConnected()) {
                    mqttClient.disconnect();
                }
                if (mqttClient != null) {
                    mqttClient.close();
                }
            } catch (MqttException ignored) {
            }
        });
        executor.shutdown();
    }
}