package com.pegdesk.android.repository.com.pegdesk.android.views.payrollsecondphase

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.text.Editable
import android.text.TextWatcher
import android.util.Log
import android.widget.ArrayAdapter
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import com.pegdesk.android.constants.PegDeskExtraIntent
import com.pegdesk.android.databinding.ActivityFlUsersBinding
import com.pegdesk.android.model.pojo.ErrorModel
import com.pegdesk.android.repository.com.pegdesk.android.adapters.simple.FLUsersAdapter
import com.pegdesk.android.repository.com.pegdesk.android.model.response.PayrollFrontlineUserLists
import com.pegdesk.android.repository.com.pegdesk.android.model.response.UserData
import com.pegdesk.android.repository.com.pegdesk.android.viewmodels.FLUserViewModel
import com.pegdesk.android.repository.com.pegdesk.android.viewmodels.GetUserViewModel
import com.pegdesk.android.repository.com.pegdesk.android.views.payroll.PayrollCalendarViewNewActivity
import com.pegdesk.android.repository.com.pegdesk.android.views.payrollphasethree.TimeSheetListActivity
import com.pegdesk.android.views.base.MyAppCompatActivity
import com.pegdesk.android.views.main.MainActivity
import com.pegdesk.android.views.payroll.PayrollCalendarViewActivity
import com.pegdesk.android.views.payroll.ShiftCalendarViewActivity



class FrontlineUsersActivity : MyAppCompatActivity() {

    val viewModels: FLUserViewModel by lazy {
        ViewModelProvider(this).get(FLUserViewModel::class.java)
    }

    private val UserviewModel: GetUserViewModel by lazy {
        ViewModelProvider(this).get(GetUserViewModel::class.java)
    }

    private lateinit var autoCompleteAdapter: ArrayAdapter<String>

    private val frontline: MutableList<UserData> = mutableListOf()

    var Frontline_ID:Int?=null

    var adapter: FLUsersAdapter? = null

    var UserList: ArrayList<PayrollFrontlineUserLists> = ArrayList()

    private lateinit var binding: ActivityFlUsersBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityFlUsersBinding.inflate(layoutInflater)
        setContentView(binding.root)

        initViews()
        setUpLoader(viewModels)

    }

    private fun initViews() {

        binding.flUserToolbar.toolbarTitle.text = "${"Frontline Users"}"

        binding.flUserToolbar.imgClose.setOnClickListener {
            val intent = Intent(this, MainActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(intent)

        }

        viewModels.myFlUserList(100, 1, "", "")

        UserviewModel.getUserListData()

        binding.goBut.setOnClickListener {

            val FLname = binding.names.text.toString()

            val UserID = binding.userId.text.toString()

            if (FLname.isNotEmpty()) {
                viewModels.myFlUserList(100, 1, FLname, "")
            } else {
                Log.d("FLname", "FL user name is empty")
            }

            if (UserID.isNotEmpty()) {
                viewModels.myFlUserList(100, 1, "", UserID)
            } else {
                Log.d("UserID", "user id is empty")
            }
        }

        binding.resetBut.setOnClickListener {
            binding.names.text.clear()
            binding.userId.text.clear()
            Handler().postDelayed({
                binding.names.dismissDropDown()
            }, 1)

            Handler().postDelayed({
                viewModels.myFlUserList(100, 1, "", "")
            }, 2)

        }


        adapter = FLUsersAdapter(this)

        binding.flRecyclerview.adapter = adapter

        binding.flRecyclerview.layoutManager =
            LinearLayoutManager(this, LinearLayoutManager.VERTICAL, false)


        adapter!!.availablity = { FLuserData ->

            Log.d("message", "Availablity Clicked" + FLuserData.id)
            val intent =Intent(this, PayrollCalendarViewNewActivity::class.java)
            intent.putExtra(PegDeskExtraIntent.FRONTLINE_ID,FLuserData.id.toString())
            startActivity(intent)
        }

        adapter!!.shift = { FLuserData ->

            Log.d("message", "Shift Clicked" + FLuserData.id)
            val intent = Intent(this, ShiftCalendarViewActivity::class.java)
            intent.putExtra(PegDeskExtraIntent.FRONTLINE_ID,FLuserData.id.toString())
            startActivity(intent)
        }
        adapter!!.flShift = { FLuserData ->

            Log.d("message", "Shift Clicked" + FLuserData.id)
            val intent = Intent(this, FrontlineMyshiftsActivity::class.java)
            intent.putExtra(PegDeskExtraIntent.FRONTLINE_ID,FLuserData.id.toString())
            intent.putExtra("FromIntent","FrontlineUserList")
            startActivity(intent)
        }

        adapter!!.time = { FLuserData ->

            Log.d("message", "Timesheet ID" + FLuserData.id)
            val intent = Intent(this, TimeSheetListActivity::class.java)
            intent.putExtra(PegDeskExtraIntent.FRONTLINE_ID, FLuserData.id.toString())
            startActivity(intent)
        }

        autoCompleteAdapter = ArrayAdapter(this, android.R.layout.simple_dropdown_item_1line)
        binding.names.setAdapter(autoCompleteAdapter)

        binding.names.setOnClickListener {
            binding.names.showDropDown()
        }

        binding.names.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}

            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                autoCompleteAdapter.filter.filter(s)
            }

            override fun afterTextChanged(s: Editable?) {}
        })

        binding.names.setOnItemClickListener { _, _, position, _ ->
            Log.d("Selection", "Item selected at position $position")

            if (position >= 0 && position < frontline.size) {
                val selectedUser = frontline[position]

                Log.d("Frontline User", "ID: ${selectedUser.id}")

                val frontline_User = selectedUser.id

                Frontline_ID = frontline_User

            } else {
                Log.e("Selected Details", "Selected index is out of bounds")
            }
        }

    }



    override fun initObservers() {

        viewModels.myFLUserLiveData.observe(this,{

            adapter?.updatePublic(it)
            UserList =
                it as ArrayList<PayrollFrontlineUserLists>
            if (UserList.isEmpty()){
                Log.d("message", "my message")
            }

            Log.d(TAG, "initObservers: ${listOf(it).size}")
        })

        viewModels.FLCountData.observe(this,{

            val count = it.toString()

            binding.flUserToolbar.toolbarTitle.text = "${"Frontline Users "}(${count})"

            hideProgress()


        })

        UserviewModel.shiftLiveData.observe(this,{ users ->

            hideProgress()

            val userNames = users.map { it.first_name} //{ it.first_name + " " + it.last_name}
            frontline.clear()
            frontline.addAll(users)
            autoCompleteAdapter.clear()
            autoCompleteAdapter.addAll(userNames)

            Log.d(TAG, "initObservers: ${listOf(users).size}")

        })

    }

    override fun onErrorCalled(it: ErrorModel?) {
        it?.let {
            hideProgress()
        }
        Log.d("message", "error"+it!!.message)

    }

    override fun onResume() {
        super.onResume()
        viewModels.myFlUserList(100, 1, "", "")
    }
}