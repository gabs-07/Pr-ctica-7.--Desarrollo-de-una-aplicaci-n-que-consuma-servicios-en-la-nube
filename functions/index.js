// functions/index.js
// Cloud Function que recibe título, cuerpo y lista de tokens FCM
// y los envía usando el Firebase Admin SDK.
//
// Despliegue:
//   cd functions
//   npm install
//   firebase deploy --only functions

const functions = require("firebase-functions");
const admin = require("firebase-admin");

admin.initializeApp();

exports.sendNotification = functions.https.onRequest(async (req, res) => {
  // Solo POST
  if (req.method !== "POST") {
    return res.status(405).send("Method Not Allowed");
  }

  const { title, body, tokens } = req.body;

  if (!title || !body || !Array.isArray(tokens) || tokens.length === 0) {
    return res.status(400).json({ error: "Parámetros inválidos" });
  }

  try {
    // Envío a múltiples tokens (máx 500 por llamada según FCM)
    const chunks = [];
    for (let i = 0; i < tokens.length; i += 500) {
      chunks.push(tokens.slice(i, i + 500));
    }

    const results = [];
    for (const chunk of chunks) {
      const response = await admin.messaging().sendEachForMulticast({
        tokens: chunk,
        notification: { title, body },
        android: {
          priority: "high",
          notification: {
            channelId: "notifyapp_channel",
            sound: "default",
          },
        },
      });
      results.push(response);
    }

    const successCount = results.reduce((acc, r) => acc + r.successCount, 0);
    const failureCount = results.reduce((acc, r) => acc + r.failureCount, 0);

    return res.status(200).json({
      message: "Notificaciones enviadas",
      successCount,
      failureCount,
    });
  } catch (error) {
    console.error("Error enviando FCM:", error);
    return res.status(500).json({ error: error.message });
  }
});
