package ao.ridehailing.passenger.core.copy

object Copy {
    const val InvalidPhone = "Número angolano inválido. Formato: 9XX XXX XXX"
    const val ForeignPhone = "Apenas números angolanos (+244) são suportados."
    const val NoDrivers = "Tente novamente em alguns minutos"
    const val Offline = "Sem rede — a viagem continua, a tentar reconectar..."
    const val DevBanner = "DEV MODE — LOGIN BYPASSED"
    const val Searching = "A procurar motorista..."
    const val DriverNear = "O motorista está a chegar"
    const val DriverArrived = "O seu motorista chegou"
    const val WalkToCar = "Vá até ao carro"
    const val CardDeclined = "Cartão recusado. Escolha outro método."
    const val CashHand = "Entregue o valor ao motorista"
    const val QuickWhere = "Onde está?"
    const val QuickComing = "A descer agora"
    const val QuickHere = "Já estou no local"
    const val QuickThanks = "Obrigado!"
    const val SafeDrive = "Condução segura"
    const val CleanCar = "Carro limpo"
    const val OnTime = "Pontual"
    const val Kind = "Simpatia"
    const val Efficient = "Rota eficiente"
    const val Misconduct = "Conduta inadequada"
    const val Dangerous = "Conduta perigosa"
    const val Harassment = "Assédio"
    const val WrongFare = "Cobrança incorreta"
    const val Other = "Outro"
    val ratingTags = listOf(SafeDrive, CleanCar, OnTime, Kind, Efficient)
    val reportCategories = listOf(Misconduct, Dangerous, Harassment, WrongFare, Other)
    val quickMessages = listOf(QuickWhere, QuickComing, QuickHere, QuickThanks)
    val tipPresets = listOf(200L, 500L, 1_000L)
}
