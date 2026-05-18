package dlhk.go.idn.ui.app

import android.content.Intent
import android.location.Address
import android.location.Geocoder
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.core.content.ContextCompat
import androidx.databinding.DataBindingUtil
import com.google.android.gms.common.api.Status
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.GoogleMap
import com.google.android.gms.maps.OnMapReadyCallback
import com.google.android.gms.maps.SupportMapFragment
import com.google.android.gms.maps.model.BitmapDescriptorFactory
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.MarkerOptions
import com.google.android.libraries.places.api.Places
import com.google.android.libraries.places.api.model.Place
import com.google.android.libraries.places.api.model.TypeFilter
import com.google.android.libraries.places.api.net.PlacesClient
import com.google.android.libraries.places.widget.AutocompleteSupportFragment
import com.google.android.libraries.places.widget.listener.PlaceSelectionListener
import dlhk.go.idn.R
import dlhk.go.idn.base.BaseActivity
import dlhk.go.idn.configs.ProtocolCode
import dlhk.go.idn.databinding.ActivityMapsBinding
import java.util.*

class MapsActivity : BaseActivity(), OnMapReadyCallback, GoogleMap.OnCameraMoveListener,
    GoogleMap.OnCameraIdleListener, View.OnClickListener {
    private lateinit var binding: ActivityMapsBinding
    private lateinit var mMap: GoogleMap
    private var longitude: Double?=null
    private var latitude: Double?=null
    private var address: String? = ""
    var placesClient: PlacesClient? = null
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = DataBindingUtil.setContentView(this, R.layout.activity_maps)
        init()
    }

    private fun init() {
        changeStatusBar(binding.root, R.color.white)
        setToolbar(binding.toolbar, getString(R.string.title_choose_from_map), R.color.white)
        binding.btnGetLocation.setOnClickListener(this)
        latitude = intent.getDoubleExtra("latitute",-7.443989)
        longitude = intent.getDoubleExtra("longitute", 112.717339)
        val mapFragment = supportFragmentManager
            .findFragmentById(R.id.map) as SupportMapFragment
        mapFragment.getMapAsync(this)
        setupAutoCompleteFragment()
    }

    override fun onStart() {
        super.onStart()
        binding.loading.startShimmerAnimation()
    }

    /**
     * Manipulates the map once available.
     * This callback is triggered when the map is ready to be used.
     * This is where we can add markers or lines, add listeners or move the camera. In this case,
     * we just add a marker near Sydney, Australia.
     * If Google Play services is not installed on the device, the user will be prompted to install
     * it inside the SupportMapFragment. This method will only be triggered once the user has
     * installed Google Play services and returned to the app.
     */
    override fun onMapReady(googleMap: GoogleMap) {
        mMap = googleMap

        // Add a marker in Sydney and move the camera
        val sydney = LatLng(latitude!!, longitude!!)
        val zoomLevel = 16.0f
        mMap.addMarker(MarkerOptions().position(sydney).title("Marker in Sydney").draggable(false).visible(false))
        mMap.moveCamera(CameraUpdateFactory.newLatLngZoom(sydney, zoomLevel))
        mMap.setOnCameraMoveListener(this@MapsActivity)
        mMap.setOnCameraIdleListener(this@MapsActivity)
    }

    private fun setupAutoCompleteFragment() {
        val apiKey = getString(R.string.google_maps_key);
        if (!Places.isInitialized()) {
            Places.initialize(getApplicationContext(), apiKey);
        }
        placesClient = Places.createClient(this);
        val autocompleteFragment: AutocompleteSupportFragment? =
            supportFragmentManager.findFragmentById(R.id.place_autocomplete_fragment) as AutocompleteSupportFragment?
        autocompleteFragment?.setTypeFilter(TypeFilter.CITIES);
        autocompleteFragment?.setPlaceFields(listOf(Place.Field.ID, Place.Field.NAME))
        autocompleteFragment!!.setOnPlaceSelectedListener(object :
            PlaceSelectionListener {
            override fun onPlaceSelected(place: Place) {
                Toast.makeText(applicationContext, place.name, Toast.LENGTH_SHORT).show()
            }

            override fun onError(status: Status) {
                Toast.makeText(applicationContext, status.toString(), Toast.LENGTH_SHORT)
                    .show()
                println("STATUSSSS"+status.toString())
            }
        })

    }

    override fun onCameraMove() {
        mMap.clear()
        // display imageView
        binding.tvLocation.text = ""
        binding.markerPin.visibility = View.VISIBLE
        binding.loading.visibility = View.VISIBLE
        binding.loading.startShimmerAnimation()
        binding.btnGetLocation.isEnabled = false
        binding.btnGetLocation.setBackgroundColor(ContextCompat.getColor(this, R.color.grey_light_900))
    }

    override fun onCameraIdle() {
        binding.markerPin.visibility = View.GONE
        binding.loading.visibility = View.GONE
        binding.loading.stopShimmerAnimation()
        binding.btnGetLocation.isEnabled = true
        binding.btnGetLocation.setBackgroundColor(ContextCompat.getColor(this, R.color.button_primary))
        val markerOptions = MarkerOptions().position(mMap.cameraPosition.target)
            .icon(BitmapDescriptorFactory.fromResource(R.drawable.dot))
        mMap.addMarker(markerOptions)

            val geocoder = Geocoder(this@MapsActivity, Locale.getDefault())
            longitude = markerOptions.position!!.longitude
            latitude = markerOptions?.position!!.latitude
            val addresses: List<Address> = geocoder.getFromLocation(latitude!!, longitude!!, 1)
            address = addresses[0].getAddressLine(0)
//        val city: String = addresses[0].getLocality()
//        val state: String = addresses[0].getAdminArea()
//        val zip: String = addresses[0].getPostalCode()
//        val country: String = addresses[0].getCountryName()
            binding.tvLocation.text = address
    }

    override fun onClick(p0: View?) {
        if (p0 == binding.btnGetLocation){
            val intent = Intent()
            intent.putExtra("address", address)
            intent.putExtra("longitude", longitude)
            intent.putExtra("latitude", latitude)
            setResult(ProtocolCode.GET_LOCATION_SUCCESS, intent)
            finish()
        }
    }

    override fun onSupportNavigateUp(): Boolean {
        onBackPressed()
        return true
    }

    override fun onBackPressed() {
        super.onBackPressed()
        mMap.clear()
    }
}