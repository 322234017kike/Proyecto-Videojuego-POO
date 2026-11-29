// Partes del motor de CheerpJ que usa el juego. Descargarlas juntas al inicio es
// mas rapido que pedirlas una por una. Se obtienen jugando y ejecutando
// cjGetRuntimeResources() en la consola del navegador; hay que repetirlo si cambia
// la version de CheerpJ o de Java.
const PRECARGA = {
  "/lt/17/lib/modules": [0,131072,1572864,5111808,5242880,6684672,6815744,7602176,8257536,8519680,9961472,10223616,10354688,10616832,11010048,11141120,19529728,19660800,20054016,20185088,20316160,20578304,20840448,20971520,21495808,22675456,22806528,24510464,24772608,25296896,25559040,25952256,26607616,28442624,46792704,46923776,47316992,47448064],
  "/lt/etc/users": [0,131072],
  "/lt/etc/localtime": [],
  "/lt/17/jre/lib/cheerpj-handlers.jar": [0,131072],
  "/lt/17/jre/lib/cheerpj-awt.jar": [0,131072],
  "/lt/17/jre/lib/cheerpj-jsobject.jar": [0,131072],
  "/lt/17/conf/security/java.security": [0,131072],
  "/lt/17/conf/accessibility.properties": [],
  "/lt/17/conf/swing.properties": [],
  "/lt/17/lib/fonts/badfonts.txt": [],
  "/lt/17/lib/fonts": [],
  "/lt/17/lib/fonts/fallback": [],
  "/lt/fc/fonts/fonts.conf": [0,131072],
  "/lt/fc/ttf": [],
  "/lt/fc/cache/e21edda6a7db77f35ca341e0c3cb2a22-le32d8.cache-7": [0,131072],
  "/lt/fc/ttf/LiberationSerif-Bold.ttf": [0,131072,262144,393216],
  "/lt/fc/ttf/LiberationSerif-Italic.ttf": [0,131072,262144,393216],
  "/lt/fc/ttf/LiberationSerif-Regular.ttf": [0,131072,262144,393216],
  "/lt/fc/ttf/LiberationSans-Bold.ttf": [0,131072,262144,393216],
  "/lt/fc/ttf/LiberationSans-Regular.ttf": [0,131072,262144,393216]
};
