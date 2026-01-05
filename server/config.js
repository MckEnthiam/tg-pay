export default {
  baseUrl: "https://mon-serveur.com",

  operators: {
    moov: {
      ussdTemplate: "*155*1*{receiver}*{amount}#"
    },
    yas: {
      ussdTemplate: "*145*{receiver}*{amount}#"
    }
  },

  receiverPhone: "90XXXXXX",

  matchWindowMinutes: 5
}

