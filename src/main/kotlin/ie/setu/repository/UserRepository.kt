package ie.setu.model.repository

import ie.setu.model.User
import ie.setu.model.Users
import ie.setu.utils.mapToUser
import org.jetbrains.exposed.sql.selectAll
import org.jetbrains.exposed.sql.transactions.transaction

class UserRepository {

    private val users = arrayListOf<User>(
        User(name = "Alice", email = "alice@wonderland.com", id = 0),
        User(name = "Bob", email = "bob@cat.ie", id = 1),
        User(name = "Mary", email = "mary@contrary.com", id = 2),
        User(name = "Carol", email = "carol@singer.com", id = 3)
    )

    fun getAll() : ArrayList<User>{
       val userList: ArrayList<User> = ArrayList()
        transaction {
                Users.selectAll().map {
                userList.add(
                    mapToUser(it)
                ) }
        }
        return userList
    }

    fun findById(id: Int): User?{
        return users.find {it.id == id}
    }

    fun save(user: User){
        users.add(user)
    }

    fun findByEmail(email: String) :User?{
        return users.find {it.email == email}
    }

    fun delete(id: Int){
        users.removeIf {it.id == id}
    }

    fun update(id: Int, user: User){
        val index = users.indexOfFirst { it.id == id }
        if (index != -1) {
            users[index] = user.copy(id = id)
        }else{
            throw NoSuchElementException("User with id $id not found")
        }
    }
}