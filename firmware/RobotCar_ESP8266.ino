#include <ESP8266WiFi.h>
#include <ESP8266WebServer.h>

// NodeMCU ESP-12E/12F -> L298N
const uint8_t ENA = D1;  // GPIO5, PWM motor kiri
const uint8_t IN1 = D5;  // GPIO14
const uint8_t IN2 = D6;  // GPIO12
const uint8_t ENB = D2;  // GPIO4, PWM motor kanan
const uint8_t IN3 = D7;  // GPIO13
const uint8_t IN4 = D0;  // GPIO16

const char* AP_SSID = "RobotCar-ESP";
const char* AP_PASS = "robotcar123";

ESP8266WebServer server(80);
unsigned long lastCommandMs = 0;
const unsigned long FAILSAFE_MS = 600;
int currentSpeed = 190;

void setOneMotor(int value, uint8_t en, uint8_t inA, uint8_t inB) {
  value = constrain(value, -255, 255);
  if (value > 0) {
    digitalWrite(inA, HIGH);
    digitalWrite(inB, LOW);
  } else if (value < 0) {
    digitalWrite(inA, LOW);
    digitalWrite(inB, HIGH);
  } else {
    digitalWrite(inA, LOW);
    digitalWrite(inB, LOW);
  }
  analogWrite(en, abs(value));
}

void driveMotors(int left, int right) {
  setOneMotor(left, ENA, IN1, IN2);
  setOneMotor(right, ENB, IN3, IN4);
  lastCommandMs = millis();
}

void stopMotors() {
  analogWrite(ENA, 0);
  analogWrite(ENB, 0);
  digitalWrite(IN1, LOW); digitalWrite(IN2, LOW);
  digitalWrite(IN3, LOW); digitalWrite(IN4, LOW);
}

void sendJson(const String& body, int code = 200) {
  server.sendHeader("Cache-Control", "no-store");
  server.send(code, "application/json", body);
}

void handleRoot() {
  sendJson("{\"name\":\"RobotCar ESP8266\",\"ip\":\"192.168.4.1\",\"status\":\"ready\"}");
}

void handleDrive() {
  if (!server.hasArg("l") || !server.hasArg("r")) {
    sendJson("{\"ok\":false,\"error\":\"missing l/r\"}", 400);
    return;
  }
  int left = constrain(server.arg("l").toInt(), -255, 255);
  int right = constrain(server.arg("r").toInt(), -255, 255);
  driveMotors(left, right);
  sendJson("{\"ok\":true}");
}

void handleStop() {
  stopMotors();
  lastCommandMs = millis();
  sendJson("{\"ok\":true,\"stopped\":true}");
}

void handleSpeed() {
  if (!server.hasArg("value")) {
    sendJson("{\"ok\":false,\"error\":\"missing value\"}", 400);
    return;
  }
  currentSpeed = constrain(server.arg("value").toInt(), 0, 255);
  sendJson("{\"ok\":true,\"speed\":" + String(currentSpeed) + "}");
}

void setup() {
  pinMode(ENA, OUTPUT); pinMode(IN1, OUTPUT); pinMode(IN2, OUTPUT);
  pinMode(ENB, OUTPUT); pinMode(IN3, OUTPUT); pinMode(IN4, OUTPUT);
  analogWriteRange(255);
  analogWriteFreq(1000);
  stopMotors();

  WiFi.mode(WIFI_AP);
  WiFi.softAP(AP_SSID, AP_PASS);
  delay(200);

  server.on("/", HTTP_GET, handleRoot);
  server.on("/drive", HTTP_GET, handleDrive);
  server.on("/stop", HTTP_GET, handleStop);
  server.on("/speed", HTTP_GET, handleSpeed);
  server.onNotFound([]() { sendJson("{\"ok\":false,\"error\":\"not found\"}", 404); });
  server.begin();
  lastCommandMs = millis();
}

void loop() {
  server.handleClient();

  // Failsafe: bila perintah kendali berhenti datang, motor dihentikan.
  if (millis() - lastCommandMs > FAILSAFE_MS) {
    stopMotors();
  }
}
