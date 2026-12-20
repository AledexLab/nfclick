#include <Arduino.h>
#include <MFRC522.h>
#include <WiFi.h>
#include <HTTPClient.h>
#include <SPI.h>
#include <secrets.h>

#define SERVER_URL "http://192.168.0.19:8080/api/scans"
#define DEVICE_ID "E6FC23DA"

#define SS_PIN 5
#define RST_PIN 22
#define SCK_PIN 18
#define MISO_PIN 19
#define MOSI_PIN 23

#define GREEN_PIN 14
#define RED_PIN 12
#define ZOOMER_PIN 27

MFRC522 rfid(SS_PIN, RST_PIN);

void peep(int zoomer_pin, int delay_time);
void pepepe(int zoomer_pin);
void sendScan(String tag_uid, String device_id);

void setup()
{
  Serial.begin(115200);
  pinMode(RED_PIN, OUTPUT);
  pinMode(GREEN_PIN, OUTPUT);
  pinMode(ZOOMER_PIN, OUTPUT);

  WiFi.mode(WIFI_STA);
  WiFi.begin(WIFI_SSID, WIFI_PASS);

  digitalWrite(RED_PIN, 1);
  Serial.println("Connecting to WIFI...");
  while (WiFi.status() != WL_CONNECTED)
  {
    Serial.println(".");
    delay(500);
  }
  Serial.println("\nConnected!\n");
  digitalWrite(RED_PIN, 0);
  digitalWrite(GREEN_PIN, 1);
  delay(300);
  digitalWrite(GREEN_PIN, 0);

  Serial.printf("ESP IP: %s\n", WiFi.localIP().toString().c_str());

  Serial.println("RFID scanner connecting...");
  SPI.begin(SCK_PIN, MISO_PIN, MOSI_PIN, SS_PIN);
  rfid.PCD_Init();

  Serial.println("RC522 ready!");
  peep(ZOOMER_PIN, 150);
}

void loop()
{
  // Нет новой карты — ждём дальше
  if (!rfid.PICC_IsNewCardPresent())
  {
    return;
  }

  // Не удалось прочитать карту
  if (!rfid.PICC_ReadCardSerial())
  {
    return;
  }

  Serial.print("UID: ");
  String tag_uid = "";

  for (byte i = 0; i < rfid.uid.size; i++)
  {
    if (rfid.uid.uidByte[i] < 0x10)
    {
      tag_uid += "0";
    }

    tag_uid += String(rfid.uid.uidByte[i], HEX);
    // Serial.print(rfid.uid.uidByte[i], HEX);
  }
  Serial.println(tag_uid);

  sendScan(tag_uid); // POST json
  pepepe(ZOOMER_PIN);

  rfid.PICC_HaltA();
  rfid.PCD_StopCrypto1();
}

void sendScan(String tag_uid, String device_id = DEVICE_ID)
{

  if (WiFi.status() != WL_CONNECTED)
  {
    Serial.println("Wi-FI is not connected!");
    return;
  }

  WiFiClient client;
  HTTPClient http;

  if (!http.begin(client, SERVER_URL))
  {
    Serial.println("HTTP initialization failed!");
  }

  http.setTimeout(5000);
  http.addHeader("Content-Type", "application/json");
  String idempotencyKey = String(ESP.getEfuseMac(), HEX) + "-" + String(micros());
  http.addHeader("Idempotency-Key", idempotencyKey);
  http.addHeader("X-Request-ID", idempotencyKey);

  String json = "{\"tag_uid\":\"" + tag_uid + "\", \"device_id\":\"" + device_id + "\"}";

  int status_code = http.POST(json);

  if (status_code > 0)
  {
    if (status_code >= 200 && status_code < 300)
    {
      Serial.print("CODE: ");
      Serial.println(status_code);
      Serial.println("Data successfully sent!");
    }
    else
    {
      Serial.print("CODE: ");
      Serial.println(status_code);
      Serial.println("Server returned error!");
    }
  }
  else
  {
    Serial.println("Connection error!");
    Serial.println(HTTPClient::errorToString(status_code));
  }

  http.end();
}

void peep(int zoomer_pin, int delay_time)
{
  digitalWrite(zoomer_pin, 1);
  delay(delay_time);
  digitalWrite(zoomer_pin, 0);
}

void pepepe(int zoomer_pin)
{
  digitalWrite(zoomer_pin, 1);
  delay(80);
  digitalWrite(zoomer_pin, 0);
  delay(80);
  digitalWrite(zoomer_pin, 1);
  delay(80);
  digitalWrite(zoomer_pin, 0);
  delay(80);
  digitalWrite(zoomer_pin, 1);
  delay(80);
  digitalWrite(zoomer_pin, 0);
}