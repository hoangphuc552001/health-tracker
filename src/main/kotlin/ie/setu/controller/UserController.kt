package ie.setu.controller

import ie.setu.domain.User
import ie.setu.dto.response.UserResponseDto
import ie.setu.exception.UserNotFoundException
import ie.setu.model.repository.UserDAO
import ie.setu.utils.jsonToObject
import io.javalin.http.Context

object UserController {

    private val userDao = UserDAO()

    fun getAllUsers(ctx: Context) {
        val users = userDao.getAll()
        if (users.isNotEmpty()) {
            ctx.status(200)
        }
        else{
            throw UserNotFoundException("No users found")
        }
        ctx.json(users)
    }

    fun getUserByUserId(ctx: Context) {
        val user = userDao.findById(ctx.pathParam("user-id").toInt())
        if (user != null) {
            ctx.json(user)
        } else {
            throw UserNotFoundException("User with id ${ctx.pathParam("user-id")} not found")
        }
    }

    fun addUser(ctx: Context) {
        val user : User = jsonToObject(ctx.body())
        val userId = userDao.save(user)
        if (userId != null) {
           val userResponse = UserResponseDto.fromUser(
                user.copy(id = userId)
            )
            ctx.json(userResponse)
            ctx.status(201)
        }
    }
    fun getUserByEmail(ctx: Context) {
        val user = userDao.findByEmail(ctx.pathParam("email"))
        if (user != null) {
            ctx.json(user)
        }else{
            throw UserNotFoundException("User with email ${ctx.pathParam("email")} not found")
        }
    }


    fun deleteUser(ctx: Context){
        if (userDao.delete(ctx.pathParam("user-id").toInt()) != 0)
            ctx.status(204)
        else
            throw UserNotFoundException("No users found")
    }

    fun updateUser(ctx: Context){
        val foundUser : User = jsonToObject(ctx.body())
        if ((userDao.update(id = ctx.pathParam("user-id").toInt(), user=foundUser)) != 0)
            ctx.status(204)
        else
            throw UserNotFoundException("No users found")
    }
}

