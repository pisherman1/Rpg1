package com.rpg1.web

import com.rpg1.render.Gl
import org.khronos.webgl.Uint8Array
import org.khronos.webgl.set
import org.w3c.dom.HTMLCanvasElement

/** WebGL 2 backend using the JS bridge in bridge.js. */
class WebGl(canvas: HTMLCanvasElement) : Gl {
    init {
        if (!jsInitGl(canvas)) error("WebGL 2 is required")
    }

    override fun createShader(type: Int) = jsCreateShader(type)
    override fun shaderSource(shader: Int, source: String) = jsShaderSource(shader, source)
    override fun compileShader(shader: Int) = jsCompileShader(shader)
    override fun getShaderCompiled(shader: Int) = jsGetShaderCompiled(shader)
    override fun getShaderInfoLog(shader: Int) = jsGetShaderInfoLog(shader)
    override fun deleteShader(shader: Int) = jsDeleteShader(shader)
    override fun createProgram() = jsCreateProgram()
    override fun attachShader(program: Int, shader: Int) = jsAttachShader(program, shader)
    override fun linkProgram(program: Int) = jsLinkProgram(program)
    override fun getProgramLinked(program: Int) = jsGetProgramLinked(program)
    override fun getProgramInfoLog(program: Int) = jsGetProgramInfoLog(program)
    override fun useProgram(program: Int) = jsUseProgram(program)
    override fun getUniformLocation(program: Int, name: String) = jsGetUniformLocation(program, name)
    override fun uniform1i(location: Int, v: Int) = jsUniform1i(location, v)
    override fun uniform1f(location: Int, v: Float) = jsUniform1f(location, v)
    override fun uniform2f(location: Int, x: Float, y: Float) = jsUniform2f(location, x, y)
    override fun uniform4f(location: Int, x: Float, y: Float, z: Float, w: Float) = jsUniform4f(location, x, y, z, w)

    override fun genVertexArray() = jsGenVertexArray()
    override fun bindVertexArray(vao: Int) = jsBindVertexArray(vao)
    override fun genBuffer() = jsGenBuffer()
    override fun bindBuffer(target: Int, buffer: Int) = jsBindBuffer(target, buffer)
    override fun bufferData(target: Int, sizeBytes: Int, data: ByteArray?, usage: Int) =
        jsBufferData(target, sizeBytes, data?.toUint8(), usage)
    override fun bufferSubData(target: Int, offsetBytes: Int, sizeBytes: Int, data: ByteArray) =
        jsBufferSubData(target, offsetBytes, data.toUint8())
    override fun vertexAttribPointer(index: Int, size: Int, type: Int, normalized: Boolean, stride: Int, offset: Int) =
        jsVertexAttribPointer(index, size, type, normalized, stride, offset)
    override fun enableVertexAttribArray(index: Int) = jsEnableVertexAttribArray(index)
    override fun drawElements(mode: Int, count: Int, type: Int, offset: Int) = jsDrawElements(mode, count, type, offset)
    override fun drawArrays(mode: Int, first: Int, count: Int) = jsDrawArrays(mode, first, count)

    override fun genTexture() = jsGenTexture()
    override fun bindTexture(target: Int, texture: Int) = jsBindTexture(target, texture)
    override fun activeTexture(unit: Int) = jsActiveTexture(unit)
    override fun texParameteri(target: Int, name: Int, value: Int) = jsTexParameteri(target, name, value)
    override fun texImage2D(target: Int, level: Int, internalFormat: Int, width: Int, height: Int, format: Int, type: Int, data: ByteArray?) =
        jsTexImage2D(target, level, internalFormat, width, height, format, type, data?.toUint8())
    override fun pixelStorei(name: Int, value: Int) = jsPixelStorei(name, value)

    override fun genFramebuffer() = jsGenFramebuffer()
    override fun bindFramebuffer(target: Int, framebuffer: Int) = jsBindFramebuffer(target, framebuffer)
    override fun framebufferTexture2D(target: Int, attachment: Int, texTarget: Int, texture: Int, level: Int) =
        jsFramebufferTexture2D(target, attachment, texTarget, texture, level)
    override fun checkFramebufferStatus(target: Int) = jsCheckFramebufferStatus(target)

    override fun viewport(x: Int, y: Int, width: Int, height: Int) = jsViewport(x, y, width, height)
    override fun clearColor(r: Float, g: Float, b: Float, a: Float) = jsClearColor(r, g, b, a)
    override fun clear(mask: Int) = jsClear(mask)
    override fun enable(cap: Int) = jsEnable(cap)
    override fun disable(cap: Int) = jsDisable(cap)
    override fun blendFunc(src: Int, dst: Int) = jsBlendFunc(src, dst)
    override fun getError() = jsGetError()
}

internal fun ByteArray.toUint8(): Uint8Array {
    val out = Uint8Array(size)
    for (i in indices) out[i] = this[i]
    return out
}

private fun jsInitGl(canvas: HTMLCanvasElement): Boolean = js("DungeonDelver.initGl(canvas)")
private fun jsCreateShader(type: Int): Int = js("DungeonDelver.createShader(type)")
private fun jsShaderSource(shader: Int, source: String) { js("DungeonDelver.shaderSource(shader, source)") }
private fun jsCompileShader(shader: Int) { js("DungeonDelver.compileShader(shader)") }
private fun jsGetShaderCompiled(shader: Int): Boolean = js("DungeonDelver.getShaderCompiled(shader)")
private fun jsGetShaderInfoLog(shader: Int): String = js("DungeonDelver.getShaderInfoLog(shader)")
private fun jsDeleteShader(shader: Int) { js("DungeonDelver.deleteShader(shader)") }
private fun jsCreateProgram(): Int = js("DungeonDelver.createProgram()")
private fun jsAttachShader(program: Int, shader: Int) { js("DungeonDelver.attachShader(program, shader)") }
private fun jsLinkProgram(program: Int) { js("DungeonDelver.linkProgram(program)") }
private fun jsGetProgramLinked(program: Int): Boolean = js("DungeonDelver.getProgramLinked(program)")
private fun jsGetProgramInfoLog(program: Int): String = js("DungeonDelver.getProgramInfoLog(program)")
private fun jsUseProgram(program: Int) { js("DungeonDelver.useProgram(program)") }
private fun jsGetUniformLocation(program: Int, name: String): Int = js("DungeonDelver.getUniformLocation(program, name)")
private fun jsUniform1i(location: Int, v: Int) { js("DungeonDelver.uniform1i(location, v)") }
private fun jsUniform1f(location: Int, v: Float) { js("DungeonDelver.uniform1f(location, v)") }
private fun jsUniform2f(location: Int, x: Float, y: Float) { js("DungeonDelver.uniform2f(location, x, y)") }
private fun jsUniform4f(location: Int, x: Float, y: Float, z: Float, w: Float) { js("DungeonDelver.uniform4f(location, x, y, z, w)") }
private fun jsGenVertexArray(): Int = js("DungeonDelver.genVertexArray()")
private fun jsBindVertexArray(vao: Int) { js("DungeonDelver.bindVertexArray(vao)") }
private fun jsGenBuffer(): Int = js("DungeonDelver.genBuffer()")
private fun jsBindBuffer(target: Int, buffer: Int) { js("DungeonDelver.bindBuffer(target, buffer)") }
private fun jsBufferData(target: Int, sizeBytes: Int, data: Uint8Array?, usage: Int) { js("DungeonDelver.bufferData(target, sizeBytes, data, usage)") }
private fun jsBufferSubData(target: Int, offset: Int, data: Uint8Array) { js("DungeonDelver.bufferSubData(target, offset, data)") }
private fun jsVertexAttribPointer(index: Int, size: Int, type: Int, normalized: Boolean, stride: Int, offset: Int) {
    js("DungeonDelver.vertexAttribPointer(index, size, type, normalized, stride, offset)")
}
private fun jsEnableVertexAttribArray(index: Int) { js("DungeonDelver.enableVertexAttribArray(index)") }
private fun jsDrawElements(mode: Int, count: Int, type: Int, offset: Int) { js("DungeonDelver.drawElements(mode, count, type, offset)") }
private fun jsDrawArrays(mode: Int, first: Int, count: Int) { js("DungeonDelver.drawArrays(mode, first, count)") }
private fun jsGenTexture(): Int = js("DungeonDelver.genTexture()")
private fun jsBindTexture(target: Int, texture: Int) { js("DungeonDelver.bindTexture(target, texture)") }
private fun jsActiveTexture(unit: Int) { js("DungeonDelver.activeTexture(unit)") }
private fun jsTexParameteri(target: Int, name: Int, value: Int) { js("DungeonDelver.texParameteri(target, name, value)") }
private fun jsTexImage2D(target: Int, level: Int, internalFormat: Int, width: Int, height: Int, format: Int, type: Int, data: Uint8Array?) {
    js("DungeonDelver.texImage2D(target, level, internalFormat, width, height, format, type, data)")
}
private fun jsPixelStorei(name: Int, value: Int) { js("DungeonDelver.pixelStorei(name, value)") }
private fun jsGenFramebuffer(): Int = js("DungeonDelver.genFramebuffer()")
private fun jsBindFramebuffer(target: Int, framebuffer: Int) { js("DungeonDelver.bindFramebuffer(target, framebuffer)") }
private fun jsFramebufferTexture2D(target: Int, attachment: Int, texTarget: Int, texture: Int, level: Int) {
    js("DungeonDelver.framebufferTexture2D(target, attachment, texTarget, texture, level)")
}
private fun jsCheckFramebufferStatus(target: Int): Int = js("DungeonDelver.checkFramebufferStatus(target)")
private fun jsViewport(x: Int, y: Int, w: Int, h: Int) { js("DungeonDelver.viewport(x, y, w, h)") }
private fun jsClearColor(r: Float, g: Float, b: Float, a: Float) { js("DungeonDelver.clearColor(r, g, b, a)") }
private fun jsClear(mask: Int) { js("DungeonDelver.clear(mask)") }
private fun jsEnable(cap: Int) { js("DungeonDelver.enable(cap)") }
private fun jsDisable(cap: Int) { js("DungeonDelver.disable(cap)") }
private fun jsBlendFunc(src: Int, dst: Int) { js("DungeonDelver.blendFunc(src, dst)") }
private fun jsGetError(): Int = js("DungeonDelver.getError()")
