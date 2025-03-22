package com.module.language

class Language  {
    var code: String
    var name: String
    var nameOriginal: String
    var idIcon = 0
    var isChoose: Boolean

    constructor(code: String, name: String,nameOriginal: String, isChoose: Boolean) {
        this.code = code
        this.name = name
        this.nameOriginal = nameOriginal
        this.isChoose = isChoose
    }

    constructor(code: String, name: String,nameOriginal: String, idIcon: Int, isChoose: Boolean) {
        this.code = code
        this.name = name
        this.nameOriginal = nameOriginal
        this.idIcon = idIcon
        this.isChoose = isChoose
    }
}
